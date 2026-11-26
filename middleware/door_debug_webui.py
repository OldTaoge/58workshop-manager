"""Local WebUI for exercising a single door controller safely.

This is intentionally separate from the queue worker. It keeps credentials and
the controller session in memory only, binds to localhost by default, and
blocks real-device writes unless the process was started with ``--allow-writes``
and the request explicitly enables the write switch.
"""

from __future__ import annotations

import argparse
import json
import logging
import threading
import time
from dataclasses import dataclass, field
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any
from urllib.parse import parse_qs, urlparse

from door_sync_service import (
    HikvisionDoorClient,
    MockDoorClient,
    ServiceConfig,
)


LOG = logging.getLogger("door-debug-webui")
MAX_BODY_BYTES = 8_000_000


def now_text() -> str:
    return time.strftime("%H:%M:%S")


@dataclass
class DebugState:
    address: str
    username: str
    password: str
    mock: bool
    verify_tls: bool
    security: str
    iv: str
    face_token: str
    process_allows_writes: bool
    client: Any = None
    write_switch: bool = False
    connected: bool = False
    users: list[dict[str, Any]] = field(default_factory=list)
    logs: list[dict[str, Any]] = field(default_factory=list)
    lock: threading.RLock = field(default_factory=threading.RLock, repr=False)

    def config(self) -> ServiceConfig:
        return ServiceConfig(
            backend_url="http://localhost:8080/api",
            api_key="",
            device_username=self.username,
            device_password=self.password,
            verify_tls=self.verify_tls,
            allow_writes=self.process_allows_writes and self.write_switch,
            security=self.security,
            iv=self.iv,
            face_token=self.face_token,
        )

    def log(self, action: str, ok: bool, detail: str) -> None:
        with self.lock:
            self.logs.insert(0, {
                "time": now_text(),
                "action": action,
                "ok": ok,
                "detail": detail[:500],
            })
            del self.logs[80:]

    def rebuild_client(self) -> None:
        self.client = MockDoorClient(self.address) if self.mock else HikvisionDoorClient(
            self.address,
            self.config(),
        )
        self.connected = False

    def snapshot(self) -> dict[str, Any]:
        with self.lock:
            auth_mode = getattr(self.client, "auth_mode", "mock" if self.mock else "session")
            return {
                "address": self.address,
                "username": self.username,
                "mock": self.mock,
                "verifyTls": self.verify_tls,
                "securityConfigured": bool(self.security and self.iv),
                "faceTokenConfigured": bool(self.face_token),
                "processAllowsWrites": self.process_allows_writes,
                "writeEnabled": self.write_switch,
                "connected": self.connected,
                "authMode": auth_mode,
                "users": self.users,
                "logs": self.logs,
            }


class DebugServer(ThreadingHTTPServer):
    allow_reuse_address = True


def json_bytes(payload: Any) -> bytes:
    return json.dumps(payload, ensure_ascii=False).encode("utf-8")


def user_from_payload(payload: dict[str, Any]) -> dict[str, Any]:
    user = payload.get("user", payload)
    if not isinstance(user, dict):
        raise ValueError("user must be an object")
    normalized = {
        "employeeNo": str(user.get("employeeNo", "")).strip(),
        "username": str(user.get("username", "")).strip(),
        "fullName": str(user.get("fullName", "")).strip(),
        "active": bool(user.get("active", True)),
    }
    if not (normalized["employeeNo"] or normalized["username"]):
        raise ValueError("employeeNo or username is required")
    if not normalized["fullName"]:
        normalized["fullName"] = normalized["username"] or normalized["employeeNo"]
    return normalized


def sanitize_user(user: Any) -> dict[str, Any]:
    """Keep device search results useful without reflecting credential fields."""
    if not isinstance(user, dict):
        return {"name": str(user)}
    allowed = ("employeeNo", "name", "fullName", "userType", "Valid", "doorRight", "numOfFace", "faceURL",
               "RightPlan", "gender", "roomNumber", "floorNumber", "userVerifyMode")
    return {key: user[key] for key in allowed if key in user}


def create_handler(state: DebugState):
    html_path = Path(__file__).with_name("door_debug_webui.html")

    class Handler(BaseHTTPRequestHandler):
        server_version = "58manager-door-debug/1.0"

        def log_message(self, fmt: str, *args: Any) -> None:
            LOG.debug("%s - %s", self.address_string(), fmt % args)

        def send_json(self, payload: Any, status: int = 200) -> None:
            body = json_bytes(payload)
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Cache-Control", "no-store")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def fail(self, message: str, status: int = 400) -> None:
            self.send_json({"ok": False, "error": message}, status)

        def read_json(self) -> dict[str, Any]:
            length = int(self.headers.get("Content-Length", "0"))
            if length > MAX_BODY_BYTES:
                raise ValueError("request body is too large")
            raw = self.rfile.read(length) if length else b"{}"
            payload = json.loads(raw.decode("utf-8"))
            if not isinstance(payload, dict):
                raise ValueError("request body must be a JSON object")
            return payload

        def do_GET(self) -> None:  # noqa: N802
            parsed = urlparse(self.path)
            path = parsed.path
            if path in ("/", "/index.html"):
                try:
                    body = html_path.read_bytes()
                except OSError:
                    self.fail("door_debug_webui.html is missing", 500)
                    return
                self.send_response(200)
                self.send_header("Content-Type", "text/html; charset=utf-8")
                self.send_header("Cache-Control", "no-store")
                self.send_header("Content-Length", str(len(body)))
                self.end_headers()
                self.wfile.write(body)
                return
            if path == "/api/state":
                self.send_json({"ok": True, "state": state.snapshot()})
                return
            if path == "/api/health":
                self.send_json({"ok": True, "state": state.snapshot()})
                return
            if path == "/api/users/face":
                try:
                    employee_no = str(parse_qs(parsed.query).get("employeeNo", [""])[0]).strip()
                    if not employee_no:
                        self.fail("employeeNo is required")
                        return
                    with state.lock:
                        user = next((item for item in state.users
                                     if str(item.get("employeeNo", "")) == employee_no), None)
                        if state.client is None:
                            state.rebuild_client()
                        if not state.connected:
                            state.client.login()
                            state.connected = True
                        if not user:
                            result = state.client.search_users(position=0, max_results=100)
                            found = result.get("UserInfoSearch", {}).get("UserInfo", [])
                            state.users = [sanitize_user(item) for item in found] if isinstance(found, list) else []
                            user = next((item for item in state.users
                                         if str(item.get("employeeNo", "")) == employee_no), None)
                        if not user:
                            raise FileNotFoundError("未找到该用户，请先刷新用户列表")
                        image, content_type = state.client.get_face(user)
                        state.log("查看人脸", True, f"{employee_no} / {len(image)} bytes")
                    self.send_response(200)
                    self.send_header("Content-Type", content_type)
                    self.send_header("Cache-Control", "no-store")
                    self.send_header("Content-Length", str(len(image)))
                    self.end_headers()
                    self.wfile.write(image)
                except Exception as exc:
                    LOG.exception("WebUI face download failed")
                    state.log("查看人脸", False, str(exc))
                    self.fail(str(exc), 404 if isinstance(exc, FileNotFoundError) else 502)
                return
            self.fail("not found", 404)

        def do_POST(self) -> None:  # noqa: N802
            path = urlparse(self.path).path
            try:
                payload = self.read_json()
                if path == "/api/config":
                    result = self.configure(payload)
                elif path == "/api/login":
                    result = self.login()
                elif path == "/api/search":
                    result = self.search(payload)
                elif path == "/api/users/upsert":
                    result = self.write_user(payload, delete=False)
                elif path == "/api/users/delete":
                    result = self.write_user(payload, delete=True)
                elif path == "/api/users/face":
                    result = self.upload_face(payload)
                elif path == "/api/reset":
                    result = self.reset()
                else:
                    self.fail("not found", 404)
                    return
                self.send_json({"ok": True, "result": result, "state": state.snapshot()})
            except Exception as exc:  # keep the local UI responsive after device errors
                LOG.exception("WebUI request failed: %s", path)
                state.log(path, False, str(exc))
                self.fail(str(exc), 502 if path != "/api/config" else 400)

        def configure(self, payload: dict[str, Any]) -> dict[str, Any]:
            with state.lock:
                old_key = (state.address, state.username, state.mock, state.verify_tls,
                           state.security, state.iv, state.write_switch)
                state.address = str(payload.get("address", state.address)).strip()
                state.username = str(payload.get("username", state.username)).strip()
                state.password = str(payload.get("password", state.password))
                state.mock = bool(payload.get("mock", state.mock))
                state.verify_tls = bool(payload.get("verifyTls", state.verify_tls))
                state.security = str(payload.get("security", state.security)).strip()
                state.iv = str(payload.get("iv", state.iv)).strip()
                state.face_token = str(payload.get("faceToken", state.face_token)).strip()
                state.write_switch = bool(payload.get("writeEnabled", False))
                if not state.address:
                    raise ValueError("device address is required")
                new_key = (state.address, state.username, state.mock, state.verify_tls,
                           state.security, state.iv, state.write_switch)
                if state.client is None or new_key != old_key:
                    state.rebuild_client()
                state.log("配置", True, "设备配置已更新")
                return {"message": "配置已更新"}

        def login(self) -> dict[str, Any]:
            with state.lock:
                state.client.login()
                state.connected = True
                state.log("登录", True, f"已连接 {state.address}")
                return {"message": "登录成功"}

        def search(self, payload: dict[str, Any]) -> dict[str, Any]:
            with state.lock:
                if state.client is None:
                    state.rebuild_client()
                if not state.connected:
                    state.client.login()
                    state.connected = True
                result = state.client.search_users(
                    position=max(0, int(payload.get("position", 0))),
                    max_results=min(100, max(1, int(payload.get("maxResults", 50)))),
                )
                users = result.get("UserInfoSearch", {}).get("UserInfo", [])
                state.users = [sanitize_user(user) for user in users] if isinstance(users, list) else []
                state.log("查询", True, f"返回 {len(state.users)} 个用户")
                return {"users": state.users,
                        "total": result.get("UserInfoSearch", {}).get("totalMatches", len(state.users))}

        def write_user(self, payload: dict[str, Any], delete: bool) -> dict[str, Any]:
            user = user_from_payload(payload)
            with state.lock:
                if not state.mock and not (state.process_allows_writes and state.write_switch):
                    raise PermissionError("真实设备写入未开启：启动时加 --allow-writes，并打开页面中的写入开关")
                if state.client is None:
                    state.rebuild_client()
                if not state.connected:
                    state.client.login()
                    state.connected = True
                result = state.client.delete_user(user) if delete else state.client.upsert_user(user)
                state.log("删除" if delete else "写入", True,
                          f"{user['fullName']} ({user.get('employeeNo') or user.get('username')})")
                return {"message": "删除成功" if delete else "写入成功", "raw": result}

        def reset(self) -> dict[str, Any]:
            with state.lock:
                state.rebuild_client()
                state.users = []
                state.log("重置", True, "已清除当前会话和 mock 用户")
                return {"message": "已重置"}

        def upload_face(self, payload: dict[str, Any]) -> dict[str, Any]:
            user = user_from_payload(payload)
            image_data = str(payload.get("imageData", ""))
            if not image_data.startswith("data:image/") or "," not in image_data:
                raise ValueError("imageData must be a data URL")
            header, encoded = image_data.split(",", 1)
            import base64
            import binascii
            try:
                image = base64.b64decode(encoded, validate=True)
            except (ValueError, binascii.Error) as exc:
                raise ValueError("invalid image data") from exc
            if len(image) > 5 * 1024 * 1024:
                raise ValueError("face image exceeds 5 MiB")
            content_type = header[5:].split(";", 1)[0].lower()
            if content_type not in ("image/jpeg", "image/png"):
                raise ValueError("only JPEG and PNG images are supported")
            filename = str(payload.get("filename", "face.jpg"))
            with state.lock:
                if not state.mock and not (state.process_allows_writes and state.write_switch):
                    raise PermissionError("真实设备写入未开启：启动时加 --allow-writes，并打开页面中的写入开关")
                if state.client is None:
                    state.rebuild_client()
                if not state.connected:
                    state.client.login()
                    state.connected = True
                result = state.client.upload_face(user, image, content_type, filename)
                state.log("上传人脸", True,
                          f"{user['fullName']} ({user.get('employeeNo') or user.get('username')}) / {len(image)} bytes")
                return {"message": "人脸图片上传成功", "raw": result}

    return Handler


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Local WebUI for door controller testing")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8780)
    parser.add_argument("--address", default="mock-door-1")
    parser.add_argument("--device-username", default="admin")
    parser.add_argument("--device-password", default="")
    parser.add_argument("--mock", action="store_true", help="start in mock mode")
    parser.add_argument("--allow-writes", action="store_true",
                        help="allow real-device writes when the UI switch is enabled")
    parser.add_argument("--verify-tls", action="store_true")
    parser.add_argument("--security", default="")
    parser.add_argument("--iv", default="")
    parser.add_argument("--face-token", default="")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    logging.basicConfig(level=logging.INFO,
                        format="%(asctime)s %(levelname)s %(name)s %(message)s")
    if not args.mock and not args.device_password:
        LOG.error("--device-password is required for real-device mode")
        return 2
    state = DebugState(
        address=args.address,
        username=args.device_username,
        password=args.device_password,
        mock=args.mock,
        verify_tls=args.verify_tls,
        security=args.security,
        iv=args.iv,
        face_token=args.face_token,
        process_allows_writes=args.allow_writes,
    )
    state.rebuild_client()
    server = DebugServer((args.host, args.port), create_handler(state))
    LOG.info("door WebUI listening at http://%s:%s", args.host, args.port)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        return 0
    finally:
        server.server_close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
