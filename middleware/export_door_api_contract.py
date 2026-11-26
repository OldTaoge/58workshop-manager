"""Build a sanitized API contract from door WebUI proxy capture logs."""

from __future__ import annotations

import argparse
import json
import re
import xml.etree.ElementTree as element_tree
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any
from urllib.parse import parse_qsl, urlsplit


SENSITIVE_QUERY_PARAMS = {
    "challenge",
    "iv",
    "password",
    "random",
    "salt",
    "sessionid",
    "sessiontag",
    "token",
    "username",
}
SENSITIVE_JSON_FIELDS = re.compile(
    r'(?i)("(?:password|localPassword|token|secret|authorization|sessionid|sessiontag|challenge|salt)"\s*:\s*")[^"]*(")'
)
SENSITIVE_XML_FIELDS = re.compile(
    r"(?is)(<(?:username|password|token|secret|authorization|sessionid|sessiontag|challenge|salt)\b[^>]*>)"
    r"[^<]*(</(?:username|password|token|secret|authorization|sessionid|sessiontag|challenge|salt)\s*>)"
)


def normalize_path(path: str) -> str:
    parsed = urlsplit(path)
    parameters = []
    for name, value in parse_qsl(parsed.query, keep_blank_values=True):
        rendered_value = "[REDACTED]" if name.lower() in SENSITIVE_QUERY_PARAMS else "{value}"
        parameters.append(f"{name}={rendered_value}")
    return parsed.path if not parameters else f"{parsed.path}?{'&'.join(parameters)}"


def redact_text(text: str) -> str:
    text = SENSITIVE_XML_FIELDS.sub(r"\1[REDACTED]\2", text)
    return SENSITIVE_JSON_FIELDS.sub(r"\1[REDACTED]\2", text)


def json_shape(value: Any) -> Any:
    if isinstance(value, dict):
        return {key: json_shape(child) for key, child in sorted(value.items())}
    if isinstance(value, list):
        return [json_shape(value[0])] if value else []
    if value is None:
        return "null"
    return type(value).__name__


def xml_shape(body: str) -> dict[str, Any]:
    root = element_tree.fromstring(body)

    def render(element: element_tree.Element) -> Any:
        children = list(element)
        if not children:
            return "string"
        grouped: dict[str, list[element_tree.Element]] = defaultdict(list)
        for child in children:
            grouped[child.tag].append(child)
        return {name: render(nodes[0]) if len(nodes) == 1 else [render(nodes[0])] for name, nodes in grouped.items()}

    return {root.tag: render(root)}


def body_shape(body: str | None, content_type: str | None) -> Any | None:
    if not body or body.startswith("["):
        return None
    try:
        if content_type and "json" in content_type:
            return json_shape(json.loads(body))
        if content_type and "xml" in content_type:
            return xml_shape(body)
    except (json.JSONDecodeError, element_tree.ParseError):
        return "unparsed-text"
    return "text"


def load_entries(log_path: Path) -> list[dict[str, Any]]:
    entries = []
    for line in log_path.read_text(encoding="utf-8").splitlines():
        try:
            entry = json.loads(line)
        except json.JSONDecodeError:
            continue
        if urlsplit(entry.get("path", "")).path.startswith(("/ISAPI/", "/SDK/")):
            entries.append(entry)
    return entries


def build_contract(entries: list[dict[str, Any]], samples: int) -> dict[str, Any]:
    grouped: dict[tuple[str, str], list[dict[str, Any]]] = defaultdict(list)
    for entry in entries:
        grouped[(entry.get("method", "UNKNOWN"), normalize_path(entry.get("path", "")))].append(entry)

    endpoints = []
    for (method, path), observations in sorted(grouped.items()):
        request_bodies = [redact_text(body) for entry in observations if (body := entry.get("request_body"))]
        response_bodies = [redact_text(body) for entry in observations if (body := entry.get("response_body"))]
        request_types = sorted({entry["request_headers"].get("Content-Type") for entry in observations if entry.get("request_headers", {}).get("Content-Type")})
        response_types = sorted({entry.get("response_content_type") for entry in observations if entry.get("response_content_type")})
        endpoints.append(
            {
                "method": method,
                "path": path,
                "observations": len(observations),
                "statuses": sorted({entry.get("status") for entry in observations if entry.get("status") is not None}),
                "request": {
                    "contentTypes": request_types,
                    "bodyShape": body_shape(request_bodies[0], request_types[0] if request_types else None) if request_bodies else None,
                    "samples": request_bodies[:samples],
                },
                "response": {
                    "contentTypes": response_types,
                    "bodyShape": body_shape(response_bodies[0], response_types[0] if response_types else None) if response_bodies else None,
                    "samples": response_bodies[:samples],
                },
            }
        )

    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "sourceObservations": len(entries),
        "endpoints": endpoints,
    }


def render_payload(payload: Any) -> str:
    if payload is None:
        return "未观测到请求体或响应体。"
    if isinstance(payload, (dict, list)):
        return f"```json\n{json.dumps(payload, ensure_ascii=False, indent=2)}\n```"
    return f"```text\n{payload}\n```"


def render_samples(samples: list[Any]) -> str:
    if not samples:
        return render_payload(None)
    return "\n\n".join(render_payload(sample) for sample in samples)


def render_markdown(contract: dict[str, Any]) -> str:
    lines = [
        "# 门禁控制器 API 采集文档",
        "",
        f"- 生成时间：{contract['generatedAt']}",
        f"- 已采集调用数：{contract['sourceObservations']}",
        f"- 接口数量：{len(contract['endpoints'])}",
        "- 认证：登录后请求携带 `SessionTag` 请求头和会话 Cookie；两者的实际值不会记录。",
        "- 脱敏：密码、令牌、会话 ID、challenge、salt、Cookie 和认证头均替换为 `[REDACTED]`。",
        "- `{value}` 表示该查询参数存在，但其具体值会随请求变化。",
        "",
        "## 接口目录",
        "",
    ]
    for endpoint in contract["endpoints"]:
        lines.append(f"- `{endpoint['method']} {endpoint['path']}`")

    for index, endpoint in enumerate(contract["endpoints"], start=1):
        request = endpoint["request"]
        response = endpoint["response"]
        lines.extend(
            [
                "",
                f"## {index}. `{endpoint['method']} {endpoint['path']}`",
                "",
                f"- 观测次数：{endpoint['observations']}",
                f"- 响应状态码：{', '.join(str(status) for status in endpoint['statuses']) or '未观测'}",
                f"- 请求 Content-Type：{', '.join(request['contentTypes']) or '无请求体'}",
                f"- 响应 Content-Type：{', '.join(response['contentTypes']) or '未观测'}",
                "",
                "### 请求参数结构",
                "",
                render_payload(request["bodyShape"]),
                "",
                "### 请求样例（已脱敏）",
                "",
                render_samples(request["samples"]),
                "",
                "### 响应参数结构",
                "",
                render_payload(response["bodyShape"]),
                "",
                "### 响应样例（已脱敏）",
                "",
                render_samples(response["samples"]),
            ]
        )
    return "\n".join(lines) + "\n"


def main() -> None:
    parser = argparse.ArgumentParser(description="Export a sanitized door-controller API contract from capture logs")
    parser.add_argument("--log-file", default="door_proxy_requests.jsonl")
    parser.add_argument("--output", default="door_api_contract.json")
    parser.add_argument("--markdown-output", default="door_api_contract.md")
    parser.add_argument("--samples", type=int, default=4, help="Maximum sanitized bodies retained per direction")
    args = parser.parse_args()
    if args.samples < 0:
        parser.error("--samples cannot be negative")

    base_dir = Path(__file__).resolve().parent
    log_path = Path(args.log_file)
    output_path = Path(args.output)
    markdown_output_path = Path(args.markdown_output)
    if not log_path.is_absolute():
        log_path = base_dir / log_path
    if not output_path.is_absolute():
        output_path = base_dir / output_path
    if not markdown_output_path.is_absolute():
        markdown_output_path = base_dir / markdown_output_path

    contract = build_contract(load_entries(log_path), args.samples)
    output_path.write_text(json.dumps(contract, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    markdown_output_path.write_text(render_markdown(contract), encoding="utf-8")
    print(f"Wrote {len(contract['endpoints'])} endpoints to {output_path} and {markdown_output_path}")


if __name__ == "__main__":
    main()
