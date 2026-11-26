"""Local HTTP reverse proxy for inspecting a door controller WebUI.

The proxy accepts browser traffic over HTTP and forwards it to the controller
over HTTPS while accepting its self-signed certificate. It intentionally binds
to loopback only so that device credentials and session cookies are not exposed
to the local network.
"""

from __future__ import annotations

import argparse
import gzip
import http.client
import json
import re
import ssl
import sys
import threading
import zlib
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Final
from urllib.parse import parse_qsl, urlencode, urlsplit, urlunsplit


HOP_BY_HOP_HEADERS: Final = {
    "connection",
    "keep-alive",
    "proxy-authenticate",
    "proxy-authorization",
    "te",
    "trailer",
    "transfer-encoding",
    "upgrade",
}
TEXT_CONTENT_TYPES: Final = ("text/", "application/javascript", "application/json")
CAPTURE_CONTENT_TYPES: Final = (
    "text/",
    "application/json",
    "application/xml",
    "application/x-www-form-urlencoded",
)
DEFAULT_CAPTURE_LIMIT: Final = 65_536
SENSITIVE_HEADERS: Final = {"authorization", "cookie", "set-cookie", "sessiontag"}
SENSITIVE_QUERY_PARAMS: Final = {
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
SENSITIVE_BODY_FIELDS: Final = re.compile(
    r'(?i)("(?:password|localPassword|token|secret|authorization)"\s*:\s*")[^"]*(")'
    r'|((?:password|localPassword|token|secret|authorization)=)[^&\s]+',
)
SENSITIVE_XML_FIELDS: Final = re.compile(
    r"(?is)(<(?:username|password|token|secret|authorization|sessionid|sessiontag|challenge|salt)\b[^>]*>)"
    r"[^<]*(</(?:username|password|token|secret|authorization|sessionid|sessiontag|challenge|salt)\s*>)"
)


class DoorWebUiProxy:
    def __init__(self, target_url: str, log_path: Path, capture_bodies: bool, capture_limit: int) -> None:
        target = urlsplit(target_url)
        if target.scheme != "https" or not target.hostname:
            raise ValueError("target URL must be an absolute HTTPS URL")

        self.target = target
        self.target_origin = f"https://{target.netloc}"
        self.log_path = log_path
        self.capture_bodies = capture_bodies
        self.capture_limit = capture_limit
        self.ssl_context = ssl._create_unverified_context()
        self.log_lock = threading.Lock()

    def log_request(self, **entry: object) -> None:
        entry["timestamp"] = datetime.now(timezone.utc).isoformat()
        with self.log_lock:
            self.log_path.parent.mkdir(parents=True, exist_ok=True)
            with self.log_path.open("a", encoding="utf-8") as log_file:
                log_file.write(json.dumps(entry, ensure_ascii=False) + "\n")


def make_handler(proxy: DoorWebUiProxy, local_origin: str):
    class ProxyHandler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"

        def do_GET(self) -> None:
            self.proxy_request()

        def do_POST(self) -> None:
            self.proxy_request()

        def do_PUT(self) -> None:
            self.proxy_request()

        def do_DELETE(self) -> None:
            self.proxy_request()

        def do_PATCH(self) -> None:
            self.proxy_request()

        def do_OPTIONS(self) -> None:
            self.proxy_request()

        def do_HEAD(self) -> None:
            self.proxy_request()

        def proxy_request(self) -> None:
            if self.headers.get("Upgrade"):
                self.send_error(501, "WebSocket upgrades are not supported by this proxy")
                return

            content_length = int(self.headers.get("Content-Length", "0"))
            request_body = self.rfile.read(content_length) if content_length else None
            request_headers = self.build_request_headers()
            request_path = f"{proxy.target.path.rstrip('/')}{self.path}"
            capture_api_payload = is_api_path(request_path)

            connection = http.client.HTTPSConnection(
                proxy.target.hostname,
                proxy.target.port or 443,
                context=proxy.ssl_context,
                timeout=30,
            )

            try:
                connection.request(self.command, request_path, body=request_body, headers=request_headers)
                upstream = connection.getresponse()
                response_body = upstream.read()
                response_headers = upstream.getheaders()
                content_type = upstream.getheader("Content-Type", "").lower()
                content_encoding = upstream.getheader("Content-Encoding", "").lower()
                response_rewritten = not content_encoding or content_encoding == "identity"
                if response_rewritten:
                    response_body = rewrite_text_response(response_body, content_type, proxy.target_origin, local_origin)
                captured_response_body = capture_response_body(
                    response_body,
                    content_type,
                    content_encoding,
                    proxy.capture_bodies and capture_api_payload,
                    proxy.capture_limit,
                )
            except (OSError, http.client.HTTPException) as error:
                proxy.log_request(method=self.command, path=redact_path(request_path), error=str(error))
                self.send_proxy_error()
                return
            finally:
                connection.close()

            try:
                self.send_response(upstream.status, upstream.reason)
                for header_name, header_value in response_headers:
                    lower_name = header_name.lower()
                    if lower_name in HOP_BY_HOP_HEADERS or lower_name == "content-length":
                        continue
                    if lower_name == "content-encoding" and response_rewritten:
                        continue
                    if lower_name == "location":
                        header_value = rewrite_location(header_value, proxy.target_origin, local_origin)
                    elif lower_name == "set-cookie":
                        header_value = rewrite_cookie(header_value)
                    self.send_header(header_name, header_value)

                self.send_header("Content-Length", str(len(response_body)))
                self.end_headers()
                if self.command != "HEAD" and response_body:
                    self.wfile.write(response_body)
            except (BrokenPipeError, ConnectionAbortedError, ConnectionResetError) as error:
                proxy.log_request(
                    method=self.command,
                    path=redact_path(request_path),
                    client_disconnected=True,
                    error=str(error),
                )
                return

            proxy.log_request(
                method=self.command,
                path=redact_path(request_path),
                request_headers=redact_headers(self.headers),
                request_body_bytes=len(request_body or b""),
                request_body=capture_body(
                    request_body,
                    self.headers.get("Content-Type", ""),
                    proxy.capture_bodies and capture_api_payload,
                    proxy.capture_limit,
                ),
                status=upstream.status,
                response_headers=redact_headers(response_headers),
                response_body_bytes=len(response_body),
                response_content_type=content_type or None,
                response_content_encoding=content_encoding or None,
                response_body=captured_response_body,
            )

        def send_proxy_error(self) -> None:
            try:
                self.send_error(502, "Unable to reach door controller")
            except (BrokenPipeError, ConnectionAbortedError, ConnectionResetError):
                pass

        def build_request_headers(self) -> dict[str, str]:
            headers: dict[str, str] = {}
            for name, value in self.headers.items():
                if name.lower() in HOP_BY_HOP_HEADERS or name.lower() == "host":
                    continue
                if name.lower() in {"origin", "referer"}:
                    value = value.replace(local_origin, proxy.target_origin)
                headers[name] = value

            headers["Host"] = proxy.target.netloc
            return headers

        def log_message(self, message: str, *args: object) -> None:
            sys.stderr.write("%s - %s\n" % (self.address_string(), message % args))

    return ProxyHandler


def rewrite_text_response(body: bytes, content_type: str, target_origin: str, local_origin: str) -> bytes:
    if not any(content_type.startswith(prefix) for prefix in TEXT_CONTENT_TYPES):
        return body
    try:
        text = body.decode("utf-8")
    except UnicodeDecodeError:
        return body
    return text.replace(target_origin, local_origin).replace(target_origin.replace("https://", "http://"), local_origin).encode("utf-8")


def rewrite_location(value: str, target_origin: str, local_origin: str) -> str:
    return value.replace(target_origin, local_origin)


def rewrite_cookie(value: str) -> str:
    value = re.sub(r";\s*Secure\b", "", value, flags=re.IGNORECASE)
    value = re.sub(r";\s*Domain=[^;]+", "", value, flags=re.IGNORECASE)
    value = re.sub(r";\s*SameSite=None\b", "; SameSite=Lax", value, flags=re.IGNORECASE)
    return value


def redact_headers(headers) -> dict[str, str]:
    header_items = headers.items() if hasattr(headers, "items") else headers
    return {
        name: "[REDACTED]" if name.lower() in SENSITIVE_HEADERS else value
        for name, value in header_items
    }


def redact_path(path: str) -> str:
    parsed = urlsplit(path)
    query = urlencode(
        [
            (name, "[REDACTED]" if name.lower() in SENSITIVE_QUERY_PARAMS else value)
            for name, value in parse_qsl(parsed.query, keep_blank_values=True)
        ]
    )
    return urlunsplit((parsed.scheme, parsed.netloc, parsed.path, query, parsed.fragment))


def is_api_path(path: str) -> bool:
    return urlsplit(path).path.startswith(("/ISAPI/", "/SDK/"))


def capture_response_body(
    body: bytes,
    content_type: str,
    content_encoding: str,
    enabled: bool,
    limit: int,
) -> str | None:
    decoded_body = decode_content(body, content_encoding)
    if decoded_body is None:
        return "[compressed response body omitted]" if enabled else None
    return capture_body(decoded_body, content_type, enabled, limit)


def decode_content(body: bytes, content_encoding: str) -> bytes | None:
    if not content_encoding or content_encoding == "identity":
        return body
    try:
        if content_encoding == "gzip":
            return gzip.decompress(body)
        if content_encoding == "deflate":
            try:
                return zlib.decompress(body)
            except zlib.error:
                return zlib.decompress(body, -zlib.MAX_WBITS)
    except (OSError, zlib.error):
        return None
    return None


def capture_body(body: bytes | None, content_type: str, enabled: bool, limit: int) -> str | None:
    if not enabled or not body or not any(content_type.lower().startswith(prefix) for prefix in CAPTURE_CONTENT_TYPES):
        return None
    try:
        text = body.decode("utf-8")
    except UnicodeDecodeError:
        return "[non-UTF-8 body omitted]"
    text = SENSITIVE_XML_FIELDS.sub(r"\1[REDACTED]\2", text[:limit])
    return SENSITIVE_BODY_FIELDS.sub(r"\1[REDACTED]\2\3[REDACTED]", text)


def main() -> None:
    parser = argparse.ArgumentParser(description="Reverse-proxy a self-signed door WebUI to local HTTP")
    parser.add_argument("--target", default="https://192.168.3.2", help="HTTPS URL of the door controller")
    parser.add_argument("--host", default="127.0.0.1", help="Local bind address; keep the default for safety")
    parser.add_argument("--port", type=int, default=5051, help="Local HTTP port")
    parser.add_argument(
        "--log-file",
        default="door_proxy_requests.jsonl",
        help="Sanitized request metadata log written beside this script by default",
    )
    parser.add_argument(
        "--capture-bodies",
        action="store_true",
        help="Capture sanitized request and response bodies for ISAPI and SDK calls",
    )
    parser.add_argument(
        "--capture-limit",
        type=int,
        default=DEFAULT_CAPTURE_LIMIT,
        help="Maximum captured request or response body size in bytes",
    )
    args = parser.parse_args()

    log_path = Path(args.log_file)
    if not log_path.is_absolute():
        log_path = Path(__file__).resolve().parent / log_path

    if args.capture_limit <= 0:
        parser.error("--capture-limit must be greater than zero")

    proxy = DoorWebUiProxy(args.target, log_path, args.capture_bodies, args.capture_limit)
    local_origin = f"http://{args.host}:{args.port}"
    server = ThreadingHTTPServer((args.host, args.port), make_handler(proxy, local_origin))
    print(f"Door WebUI proxy: {local_origin} -> {proxy.target_origin}")
    print(f"Sanitized request log: {log_path}")
    print("Press Ctrl+C to stop.")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
