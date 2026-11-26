"""Standalone door sync worker for local debugging and controlled deployment.

The default mode is read-only. Use ``--mock --apply`` with a task file to
exercise the complete queue/reporting flow without touching a controller.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import logging
import os
import signal
import threading
import time
import uuid
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Any
from urllib.parse import urlencode, urlparse
from xml.etree import ElementTree

import requests
import urllib3
from requests.auth import HTTPDigestAuth
from urllib3.exceptions import InsecureRequestWarning


LOG = logging.getLogger("door-sync")
SERVICE_STOP = threading.Event()


def sha256_text(value: str) -> str:
    return hashlib.sha256(value.encode("utf-8")).hexdigest()


def derive_session_password(username: str, password: str, salt: str,
                            challenge: str, iterations: int,
                            irreversible: bool) -> str:
    """Derive the Hikvision WebUI session-login challenge response."""
    if irreversible:
        digest = sha256_text(username + salt + password)
        digest = sha256_text(digest + challenge)
        for _ in range(max(iterations - 2, 0)):
            digest = sha256_text(digest)
        return digest

    digest = sha256_text(password) + challenge
    for _ in range(max(iterations - 1, 0)):
        digest = sha256_text(digest)
    return digest


def xml_text(root: ElementTree.Element, name: str) -> str:
    for element in root.iter():
        if element.tag.rsplit("}", 1)[-1] == name:
            return (element.text or "").strip()
    return ""


@dataclass
class ServiceConfig:
    backend_url: str
    api_key: str
    device_username: str
    device_password: str
    interval: float = 30.0
    timeout: float = 15.0
    verify_tls: bool = False
    allow_writes: bool = False
    security: str = ""
    iv: str = ""
    face_token: str = ""


class BackendClient:
    def __init__(self, config: ServiceConfig):
        self.base_url = config.backend_url.rstrip("/")
        self.session = requests.Session()
        self.session.headers.update({
            "Authorization": f"Bearer {config.api_key}",
            "Accept": "application/json",
        })
        self.timeout = config.timeout

    def pending_tasks(self) -> list[dict[str, Any]]:
        response = self.session.get(f"{self.base_url}/door-sync/pending", timeout=self.timeout)
        response.raise_for_status()
        payload = response.json()
        if not payload.get("success"):
            raise RuntimeError(payload.get("message", "backend rejected pending task request"))
        data = payload.get("data") or []
        if not isinstance(data, list):
            raise RuntimeError("backend pending response data is not a list")
        return data

    def report_result(self, sync_record_id: int, success: bool,
                      error_message: str | None = None, sync_revision: int | None = None) -> None:
        body = {"syncRecordId": sync_record_id, "success": success}
        if sync_revision is not None:
            body["syncRevision"] = sync_revision
        if error_message:
            body["errorMessage"] = error_message[:500]
        response = self.session.post(
            f"{self.base_url}/door-sync/user-result",
            json=body,
            timeout=self.timeout,
        )
        response.raise_for_status()
        payload = response.json()
        if not payload.get("success"):
            raise RuntimeError(payload.get("message", "backend rejected sync result"))

    def event_targets(self) -> list[dict[str, Any]]:
        response = self.session.get(f"{self.base_url}/door-sync/event-targets", timeout=self.timeout)
        response.raise_for_status()
        payload = response.json()
        if not payload.get("success"):
            raise RuntimeError(payload.get("message", "backend rejected event target request"))
        data = payload.get("data") or []
        if not isinstance(data, list):
            raise RuntimeError("backend event target response data is not a list")
        return data

    def report_event(self, event: dict[str, Any]) -> None:
        response = self.session.post(
            f"{self.base_url}/access-events",
            json=event,
            timeout=self.timeout,
        )
        response.raise_for_status()
        payload = response.json()
        if not payload.get("success"):
            raise RuntimeError(payload.get("message", "backend rejected door event"))

    def update_event_cursor(self, access_control_id: int, last_event_time: datetime | None) -> None:
        body = {
            "accessControlId": access_control_id,
            "lastEventTime": last_event_time.isoformat() if last_event_time else None,
        }
        response = self.session.post(
            f"{self.base_url}/door-sync/event-cursor",
            json=body,
            timeout=self.timeout,
        )
        response.raise_for_status()
        payload = response.json()
        if not payload.get("success"):
            raise RuntimeError(payload.get("message", "backend rejected event cursor update"))

    def download_face_image(self, image_url: str) -> tuple[bytes, str, str]:
        """Download a user's avatar from the backend for device enrollment.

        Backend avatar URLs are commonly absolute paths such as
        ``/api/uploads/avatars/...``.  Resolve those against the backend
        origin, not against ``/api`` itself, so the context path is not
        duplicated.
        """
        value = str(image_url or "").strip()
        if not value:
            raise ValueError("face image URL is empty")
        parsed = urlparse(value)
        request_session = self.session
        if parsed.scheme and parsed.netloc:
            target = value
            backend_origin = urlparse(self.base_url)
            # Never send the door-service bearer key to an arbitrary avatar
            # host.  External OIDC picture URLs are fetched anonymously.
            if (parsed.scheme.lower(), parsed.netloc.lower()) != (
                    backend_origin.scheme.lower(), backend_origin.netloc.lower()):
                request_session = requests.Session()
                request_session.trust_env = False
        elif value.startswith("/"):
            base = urlparse(self.base_url)
            target = f"{base.scheme}://{base.netloc}{value}"
        else:
            target = f"{self.base_url}/{value.lstrip('/')}"
        response = request_session.get(target, timeout=self.timeout)
        response.raise_for_status()
        content_type = response.headers.get("Content-Type", "image/jpeg").split(";", 1)[0].strip()
        if not content_type.startswith("image/"):
            raise ValueError(f"backend returned non-image content: {content_type}")
        image = response.content
        if not image:
            raise ValueError("backend returned an empty face image")
        if len(image) > 5 * 1024 * 1024:
            raise ValueError("face image exceeds 5 MiB")
        filename = Path(parsed.path or value).name or "face.jpg"
        return image, content_type, filename


class HikvisionDoorClient:
    def __init__(self, address: str, config: ServiceConfig):
        self.base_url = address.rstrip("/")
        if not self.base_url.startswith(("http://", "https://")):
            self.base_url = f"https://{self.base_url}"
        self.config = config
        self.session = requests.Session()
        # A controller address is normally a private LAN endpoint. Do not let
        # workstation HTTP(S)_PROXY variables route it through an external proxy.
        self.session.trust_env = False
        self.session.verify = config.verify_tls
        self.session.headers.update({"User-Agent": "58manager-door-sync/0.1"})
        self.session_tag = ""
        self.last_heartbeat = 0.0
        self.auth_mode = "session"
        self.digest_auth: HTTPDigestAuth | None = None
        if not config.verify_tls:
            urllib3.disable_warnings(InsecureRequestWarning)
            LOG.warning("TLS certificate verification is disabled for target=%s", self.base_url)

    def _url(self, path: str, **query: str) -> str:
        query = {key: value for key, value in query.items() if value}
        if query:
            return f"{self.base_url}{path}?{urlencode(query)}"
        return f"{self.base_url}{path}"

    def _digest_login(self) -> None:
        """Validate credentials with a normal ISAPI endpoint in Digest mode."""
        self.digest_auth = HTTPDigestAuth(
            self.config.device_username,
            self.config.device_password,
        )
        self.session.auth = self.digest_auth
        self.auth_mode = "digest"
        response = self.session.get(
            self._url("/ISAPI/System/deviceInfo"),
            timeout=self.config.timeout,
        )
        response.raise_for_status()
        self.last_heartbeat = time.time()
        LOG.info("door Digest authentication succeeded: target=%s", self.base_url)

    def login(self) -> None:
        random_value = uuid.uuid4().hex
        response = self.session.get(
            self._url(
                "/ISAPI/Security/sessionLogin/capabilities",
                username=self.config.device_username,
                random=random_value,
            ),
            timeout=self.config.timeout,
        )
        if response.status_code == 401 and "digest" in response.headers.get("WWW-Authenticate", "").lower():
            self.digest_auth = HTTPDigestAuth(
                self.config.device_username,
                self.config.device_password,
            )
            self.session.auth = self.digest_auth
            self.auth_mode = "digest"
            LOG.warning("sessionLogin capabilities requires HTTP Digest; retrying with Digest authentication")
            response = self.session.get(
                self._url(
                    "/ISAPI/Security/sessionLogin/capabilities",
                    username=self.config.device_username,
                    random=random_value,
                ),
                timeout=self.config.timeout,
            )
        if response.status_code == 401:
            LOG.warning("sessionLogin capabilities rejected; validating the device with Digest authentication")
            self._digest_login()
            return
        response.raise_for_status()
        root = ElementTree.fromstring(response.content)
        session_id = xml_text(root, "sessionID")
        challenge = xml_text(root, "challenge")
        salt = xml_text(root, "salt")
        iterations = int(xml_text(root, "iterations") or "1")
        irreversible = (xml_text(root, "isIrreversible").lower() == "true")
        session_version = xml_text(root, "sessionIDVersion") or "2"
        supports_tag = xml_text(root, "isSupportSessionTag").lower() == "true"
        if not session_id or not challenge:
            raise RuntimeError("door did not return a session challenge")

        derived_password = derive_session_password(
            self.config.device_username,
            self.config.device_password,
            salt,
            challenge,
            iterations,
            irreversible,
        )
        need_tag = "true" if supports_tag else "false"
        body = (
            '<?xml version="1.0" encoding="UTF-8"?>'
            '<SessionLogin version="2.0" xmlns="http://www.isapi.org/ver20/XMLSchema">'
            f"<userName>{self.config.device_username}</userName>"
            f"<password>{derived_password}</password>"
            f"<sessionID>{session_id}</sessionID>"
            "<isSessionIDValidLongTerm>false</isSessionIDValidLongTerm>"
            f"<sessionIDVersion>{session_version}</sessionIDVersion>"
            f"<isNeedSessionTag>{need_tag}</isNeedSessionTag>"
            "</SessionLogin>"
        )
        response = self.session.post(
            self._url("/ISAPI/Security/sessionLogin", timeStamp=str(int(time.time() * 1000))),
            data=body.encode("utf-8"),
            headers={"Content-Type": "application/xml; charset=UTF-8"},
            timeout=self.config.timeout,
        )
        if response.status_code == 401:
            LOG.warning("sessionLogin was rejected; using Digest authentication for ISAPI requests")
            self._digest_login()
            return
        response.raise_for_status()
        if "statusCode>1<" not in response.text and "statusString>OK" not in response.text:
            LOG.warning("sessionLogin returned a non-OK response; using Digest authentication for ISAPI requests")
            self._digest_login()
            return
        self.session_tag = response.headers.get("SessionTag", "")
        if supports_tag and not self.session_tag:
            LOG.warning("door login succeeded without a SessionTag response header")
        self.last_heartbeat = time.time()
        LOG.info("door login succeeded: target=%s", self.base_url)

    def heartbeat(self) -> None:
        """Keep a session-login session alive between polling cycles."""
        if not self.session_tag:
            return
        response = self.session.put(
            self._url("/ISAPI/Security/sessionHeartbeat"),
            data=b"",
            headers={"SessionTag": self.session_tag},
            timeout=self.config.timeout,
        )
        if response.status_code in (401, 403):
            self.session.cookies.clear()
            self.session_tag = ""
            self.login()
            return
        response.raise_for_status()
        self.last_heartbeat = time.time()

    def _request_json(self, method: str, path: str, payload: dict[str, Any],
                      retried: bool = False) -> dict[str, Any]:
        if not self.session.cookies and not (self.auth_mode == "digest" and self.digest_auth):
            self.login()
        elif self.session_tag and time.time() - self.last_heartbeat >= 20:
            self.heartbeat()
        headers = {"Content-Type": "application/x-www-form-urlencoded; charset=UTF-8"}
        if self.session_tag:
            headers["SessionTag"] = self.session_tag
        query = {"format": "json"}
        if self.config.security and self.config.iv:
            query.update(security=self.config.security, iv=self.config.iv)
        response = self.session.request(
            method,
            self._url(path, **query),
            data=json.dumps(payload, ensure_ascii=False).encode("utf-8"),
            headers=headers,
            timeout=self.config.timeout,
        )
        if response.status_code in (401, 403):
            if retried:
                response.raise_for_status()
            self.session.cookies.clear()
            self.session_tag = ""
            self.login()
            return self._request_json(method, path, payload, retried=True)
        if not response.ok:
            detail = response.text.strip().replace("\n", " ")
            raise requests.HTTPError(
                f"{response.status_code} {response.reason} for {response.url}"
                + (f"; device response: {detail[:1000]}" if detail else ""),
                response=response,
            )
        try:
            payload = response.json()
        except ValueError as exc:
            raise RuntimeError(f"device returned non-JSON response for {path}: {response.text[:500]}") from exc
        if isinstance(payload, dict) and str(payload.get("statusCode", "1")) not in {"1", "200"}:
            raise RuntimeError(f"device rejected {path}: {json.dumps(payload, ensure_ascii=False)[:1000]}")
        return payload

    def search_users(self, position: int = 0, max_results: int = 20) -> dict[str, Any]:
        payload = {
            "UserInfoSearchCond": {
                "searchID": uuid.uuid4().hex,
                "maxResults": max_results,
                "searchResultPosition": position,
            }
        }
        return self._request_json("POST", "/ISAPI/AccessControl/UserInfo/Search", payload)

    def upsert_user(self, user: dict[str, Any]) -> dict[str, Any]:
        if not self.config.allow_writes:
            raise RuntimeError("write operation blocked; pass --apply to enable")
        employee_no = str(user.get("employeeNo") or user.get("id") or user.get("username") or "").strip()
        if not employee_no:
            raise ValueError("employeeNo, id or username is required")
        payload = {
            "UserInfo": {
                "employeeNo": employee_no,
                "name": user.get("fullName") or user.get("username") or employee_no,
                "userType": "normal",
                "Valid": user.get("valid", {
                    "enable": bool(user.get("active", True)),
                    "beginTime": "2020-01-01T00:00:00",
                    "endTime": "2036-12-31T23:59:59",
                    "timeType": "local",
                }),
                "doorRight": str(user.get("doorRight", "1")),
                "RightPlan": user.get("rightPlan", [{"doorNo": 1, "planTemplateNo": "1"}]),
            }
        }
        # Hikvision firmware commonly requires POST /Record for creation and
        # PUT /Modify only for an existing employeeNo.  Probe first so a
        # reservation for a new user is not rejected with HTTP 400.
        exists: bool | None = False
        try:
            result = self.search_users_by_employee_no(employee_no)
            users = result.get("UserInfoSearch", {}).get("UserInfo", [])
            exists = any(str(item.get("employeeNo", "")) == employee_no for item in users)
        except Exception as exc:
            exists = None
            LOG.warning("could not determine whether device user exists; trying Record then Modify: %s", exc)

        # New users must be created through /Record on this firmware; existing
        # users are updated through /Modify.  If the probe is unavailable (or
        # the device races with another writer), try the alternate operation
        # once and preserve the detailed device error if both fail.
        operations = (["Modify", "Record"] if exists is True
                      else ["Record", "Modify"])
        first_error: Exception | None = None
        for operation in operations:
            try:
                return self._request_json(
                    "PUT" if operation == "Modify" else "POST",
                    f"/ISAPI/AccessControl/UserInfo/{operation}",
                    payload,
                )
            except requests.HTTPError as exc:
                first_error = first_error or exc
                if getattr(exc.response, "status_code", None) not in (400, 409):
                    raise
                LOG.warning("device rejected %s for employeeNo=%s; trying alternate operation", operation, employee_no)
        raise first_error or RuntimeError(f"unable to synchronize employeeNo={employee_no}")

    def search_users_by_employee_no(self, employee_no: str) -> dict[str, Any]:
        payload = {
            "UserInfoSearchCond": {
                "searchID": uuid.uuid4().hex,
                "maxResults": 1,
                "searchResultPosition": 0,
                "EmployeeNoList": [{"employeeNo": employee_no}],
            }
        }
        return self._request_json("POST", "/ISAPI/AccessControl/UserInfo/Search", payload)

    def search_events(self, start_time: datetime, end_time: datetime,
                      position: int = 0, max_results: int = 50) -> dict[str, Any]:
        payload = {
            "AcsEventCond": {
                "searchID": uuid.uuid4().hex,
                "searchResultPosition": position,
                "maxResults": max_results,
                "major": 0,
                "minor": 0,
                "startTime": start_time.isoformat(timespec="seconds"),
                "endTime": end_time.isoformat(timespec="seconds"),
                "timeReverseOrder": False,
            }
        }
        return self._request_json("POST", "/ISAPI/AccessControl/AcsEvent", payload)

    def upload_face(self, user: dict[str, Any], image: bytes,
                    content_type: str = "image/jpeg",
                    filename: str = "face.jpg",
                    retried: bool = False) -> dict[str, Any]:
        """Upload a face image using Hikvision FDLib multipart format."""
        if not self.config.allow_writes:
            raise RuntimeError("write operation blocked; pass --apply to enable")
        if not image:
            raise ValueError("face image is empty")
        if len(image) > 5 * 1024 * 1024:
            raise ValueError("face image exceeds 5 MiB")
        employee_no = str(user.get("employeeNo") or user.get("id") or user.get("username") or "").strip()
        if not employee_no:
            raise ValueError("employeeNo or username is required")
        boundary = f"----58manager{uuid.uuid4().hex}"
        record = {
            "faceLibType": str(user.get("faceLibType", "blackFD")),
            "FDID": str(user.get("FDID", "1")),
            "FPID": employee_no,
            "name": user.get("fullName") or user.get("username") or employee_no,
        }
        head = (
            f"--{boundary}\r\n"
            "Content-Disposition: form-data; name=\"FaceDataRecord\"\r\n"
            "Content-Type: application/json\r\n\r\n"
            f"{json.dumps(record, ensure_ascii=False)}\r\n"
            f"--{boundary}\r\n"
            f"Content-Disposition: form-data; name=\"FaceImage\"; filename=\"{filename}\"\r\n"
            f"Content-Type: {content_type}\r\n\r\n"
        ).encode("utf-8")
        body = head + image + f"\r\n--{boundary}--\r\n".encode("ascii")
        if not self.session.cookies and not (self.auth_mode == "digest" and self.digest_auth):
            self.login()
        elif self.session_tag and time.time() - self.last_heartbeat >= 20:
            self.heartbeat()
        headers = {
            "Content-Type": f"multipart/form-data; boundary={boundary}",
            "Content-Length": str(len(body)),
        }
        if self.session_tag:
            headers["SessionTag"] = self.session_tag
        query = {"format": "json"}
        if self.config.face_token:
            query["token"] = self.config.face_token
        if self.config.security and self.config.iv:
            query.update(security=self.config.security, iv=self.config.iv)
        response = self.session.put(
            self._url("/ISAPI/Intelligent/FDLib/FDSetUp", **query),
            data=body,
            headers=headers,
            timeout=max(self.config.timeout, 30),
        )
        if response.status_code in (401, 403):
            if retried:
                response.raise_for_status()
            self.session.cookies.clear()
            self.session_tag = ""
            self.login()
            return self.upload_face(user, image, content_type, filename, retried=True)
        response.raise_for_status()
        return response.json()

    def get_face(self, user: dict[str, Any], retried: bool = False) -> tuple[bytes, str]:
        """Download the enrolled face image through the authenticated session."""
        face_url = str(user.get("faceURL") or "").strip()
        if not face_url:
            raise FileNotFoundError("device did not return a faceURL for this user")
        parsed = urlparse(face_url)
        if parsed.scheme and parsed.netloc:
            # Use the configured device origin, while preserving the path the
            # controller returned. This avoids turning the WebUI into an open
            # proxy if a malformed/external URL is ever returned.
            path = parsed.path or "/"
            if parsed.query:
                path += "?" + parsed.query
            target = self._url(path)
        else:
            target = self._url(face_url if face_url.startswith("/") else "/" + face_url)
        if not self.session.cookies and not (self.auth_mode == "digest" and self.digest_auth):
            self.login()
        elif self.session_tag and time.time() - self.last_heartbeat >= 20:
            self.heartbeat()
        headers: dict[str, str] = {}
        if self.session_tag:
            headers["SessionTag"] = self.session_tag
        response = self.session.get(target, headers=headers, timeout=max(self.config.timeout, 30))
        if response.status_code in (401, 403):
            if retried:
                response.raise_for_status()
            self.session.cookies.clear()
            self.session_tag = ""
            self.login()
            return self.get_face(user, retried=True)
        response.raise_for_status()
        content_type = response.headers.get("Content-Type", "image/jpeg").split(";", 1)[0].strip()
        if not content_type.startswith("image/"):
            raise ValueError(f"device returned non-image content: {content_type}")
        return response.content, content_type

    def delete_user(self, user: dict[str, Any]) -> dict[str, Any]:
        if not self.config.allow_writes:
            raise RuntimeError("write operation blocked; pass --apply to enable")
        employee_no = str(user.get("employeeNo") or user.get("id") or user.get("username") or "").strip()
        if not employee_no:
            raise ValueError("employeeNo, id or username is required")
        return self._request_json(
            "PUT",
            "/ISAPI/AccessControl/UserInfo/Delete",
            {"UserInfoDelCond": {"EmployeeNoList": [{"employeeNo": employee_no}]}},
        )


class MockDoorClient:
    def __init__(self, address: str):
        self.address = address
        self.users: dict[str, dict[str, Any]] = {}
        self.images: dict[str, dict[str, Any]] = {}

    def login(self) -> None:
        LOG.info("mock door login succeeded: target=%s", self.address)

    def search_users(self, position: int = 0, max_results: int = 20) -> dict[str, Any]:
        values = list(self.users.values())[position:position + max_results]
        return {"UserInfoSearch": {"numOfMatches": len(values), "totalMatches": len(self.users), "UserInfo": values}}

    def upsert_user(self, user: dict[str, Any]) -> dict[str, Any]:
        key = str(user.get("employeeNo") or user.get("username") or user.get("id"))
        current = self.users.get(key, {})
        self.users[key] = {
            **current,
            "employeeNo": key,
            "name": user.get("fullName") or user.get("username"),
            "numOfFace": 1 if key in self.images else current.get("numOfFace", 0),
        }
        return {"statusCode": 1, "statusString": "OK", "subStatusCode": "ok"}

    def delete_user(self, user: dict[str, Any]) -> dict[str, Any]:
        key = str(user.get("employeeNo") or user.get("username") or user.get("id"))
        self.users.pop(key, None)
        self.images.pop(key, None)
        return {"statusCode": 1, "statusString": "OK", "subStatusCode": "ok"}

    def upload_face(self, user: dict[str, Any], image: bytes,
                    content_type: str = "image/jpeg",
                    filename: str = "face.jpg") -> dict[str, Any]:
        key = str(user.get("employeeNo") or user.get("username") or user.get("id"))
        self.images[key] = {
            "filename": filename,
            "contentType": content_type,
            "size": len(image),
            "data": bytes(image),
        }
        if key not in self.users:
            self.upsert_user(user)
        self.users[key]["numOfFace"] = 1
        return {"statusCode": 1, "statusString": "OK", "subStatusCode": "ok"}

    def get_face(self, user: dict[str, Any]) -> tuple[bytes, str]:
        key = str(user.get("employeeNo") or user.get("username") or user.get("id"))
        image = self.images.get(key)
        if not image or not image.get("data"):
            raise FileNotFoundError("mock user has no enrolled face image")
        return bytes(image["data"]), str(image.get("contentType") or "image/jpeg")

    def search_events(self, start_time: datetime, end_time: datetime,
                      position: int = 0, max_results: int = 50) -> dict[str, Any]:
        now = datetime.now().astimezone()
        values = [
            {
                "serialNo": 9001,
                "employeeNo": "42",
                "name": "调试用户",
                "doorNo": 1,
                "time": now.isoformat(timespec="seconds"),
                "major": 5,
                "minor": 75,
                "type": "openDoor",
            },
            {
                "serialNo": 9002,
                "employeeNo": "43",
                "name": "旧调试用户",
                "doorNo": 1,
                "time": now.isoformat(timespec="seconds"),
                "major": 5,
                "minor": 76,
                "type": "openDoor",
            },
        ]
        if position:
            values = []
        return {
            "AcsEvent": {
                "searchID": uuid.uuid4().hex,
                "totalMatches": len(values),
                "numOfMatches": len(values),
                "responseStatusStrg": "OK" if values else "NO MATCH",
                "InfoList": values,
            }
        }


class HealthState:
    def __init__(self):
        self.lock = threading.Lock()
        self.last_poll: float | None = None
        self.last_success: float | None = None
        self.last_error = ""
        self.tasks = 0
        self.results = 0

    def update(self, **values: Any) -> None:
        with self.lock:
            for key, value in values.items():
                setattr(self, key, value)

    def snapshot(self) -> dict[str, Any]:
        with self.lock:
            return {
                "status": "error" if self.last_error else "ok",
                "lastPoll": self.last_poll,
                "lastSuccess": self.last_success,
                "lastError": self.last_error,
                "tasks": self.tasks,
                "results": self.results,
            }


def start_health_server(state: HealthState, port: int) -> ThreadingHTTPServer:
    class Handler(BaseHTTPRequestHandler):
        def do_GET(self) -> None:  # noqa: N802
            if self.path != "/health":
                self.send_error(404)
                return
            body = json.dumps(state.snapshot(), ensure_ascii=False).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def log_message(self, format: str, *args: Any) -> None:
            return

    server = ThreadingHTTPServer(("127.0.0.1", port), Handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    return server


def parse_event_time(value: Any) -> datetime | None:
    text = str(value or "").strip()
    if not text:
        return None
    normalized = text.replace("Z", "+00:00")
    try:
        parsed = datetime.fromisoformat(normalized)
    except ValueError:
        for pattern in ("%Y-%m-%d %H:%M:%S", "%Y/%m/%d %H:%M:%S"):
            try:
                parsed = datetime.strptime(text, pattern)
                break
            except ValueError:
                continue
        else:
            return None
    if parsed.tzinfo is None:
        parsed = parsed.astimezone()
    return parsed


def normalize_open_event(event: dict[str, Any], target: dict[str, Any],
                         fallback_time: datetime) -> dict[str, Any] | None:
    """Keep only successful user openings and shape them for AccessEvent."""
    employee_no = str(
        event.get("employeeNo")
        or event.get("employeeNoString")
        or event.get("netUser")
        or ""
    ).strip()
    if not employee_no:
        return None

    event_time = parse_event_time(event.get("time") or event.get("eventTime")) or fallback_time
    serial_no = str(event.get("serialNo") or event.get("eventSerialNo") or "").strip()
    door_no = str(event.get("doorNo") or event.get("door") or "").strip()
    if serial_no:
        device_key = f"serial:{serial_no}"
    else:
        raw_key = "|".join((
            employee_no,
            door_no,
            event_time.astimezone(timezone.utc).isoformat(timespec="seconds"),
            str(event.get("type") or ""),
            str(event.get("major") or ""),
            str(event.get("minor") or ""),
        ))
        device_key = "sha256:" + hashlib.sha256(raw_key.encode("utf-8")).hexdigest()

    return {
        "accessControlId": target.get("accessControlId"),
        "accessCode": target.get("accessCode"),
        "employeeNo": employee_no,
        "name": str(event.get("name") or event.get("employeeName") or "").strip() or None,
        "eventTime": event_time.isoformat(timespec="seconds"),
        "eventType": "openDoor",
        "doorNo": door_no or None,
        "result": "success",
        "deviceEventKey": device_key,
        "remark": "采集到用户开门记录",
    }


class DoorSyncWorker:
    def __init__(self, config: ServiceConfig, mock: bool, state: HealthState):
        self.config = config
        self.mock = mock
        self.state = state
        self.backend = None if mock else BackendClient(config)
        self.clients: dict[str, Any] = {}

    def client_for(self, address: str) -> Any:
        if address not in self.clients:
            self.clients[address] = MockDoorClient(address) if self.mock else HikvisionDoorClient(address, self.config)
            self.clients[address].login()
        return self.clients[address]

    def process(self, tasks: list[dict[str, Any]], report: bool) -> int:
        processed = 0
        for task in tasks:
            address = str(task.get("ipAddress") or task.get("target") or "")
            if not address:
                LOG.error("task %s has no device address", task.get("accessControlId"))
                continue
            client = self.client_for(address)
            for user in task.get("users") or []:
                operation = str(user.get("operation", "UPSERT")).upper()
                record_id = user.get("syncRecordId")
                try:
                    if not report:
                        LOG.info("dry-run operation=%s device=%s user=%s", operation, address, user.get("username"))
                        continue
                    if operation == "DELETE":
                        client.delete_user(user)
                    elif operation == "UPSERT":
                        client.upsert_user(user)
                        # Avatar synchronization is deliberately part of the
                        # same per-user result: a user is not considered fully
                        # synchronized until its face (when supplied) is on
                        # the controller as well.
                        image_url = (user.get("faceImageUrl") or user.get("avatarUrl")
                                     or user.get("pictureUrl") or "")
                        if image_url:
                            if not self.backend:
                                raise RuntimeError("face image URL requires a backend client")
                            image, content_type, filename = self.backend.download_face_image(image_url)
                            client.upload_face(user, image, content_type, filename)
                    else:
                        raise RuntimeError(f"unsupported operation: {operation}")
                    if self.backend and record_id is not None:
                        self.backend.report_result(int(record_id), True, sync_revision=user.get("syncRevision"))
                    processed += 1
                    self.state.update(results=self.state.results + 1, last_success=time.time(), last_error="")
                except Exception as exc:  # keep other devices/users moving
                    LOG.exception("sync failed operation=%s device=%s user=%s", operation, address, user.get("username"))
                    self.state.update(last_error=str(exc))
                    if self.backend and report and record_id is not None:
                        try:
                            self.backend.report_result(int(record_id), False, str(exc), sync_revision=user.get("syncRevision"))
                        except Exception:
                            LOG.exception("failed to report sync result: record=%s", record_id)
        return processed

    def poll_once(self, task_file: Path | None, report: bool) -> int:
        if task_file:
            tasks = json.loads(task_file.read_text(encoding="utf-8"))
        elif self.backend:
            tasks = self.backend.pending_tasks()
        else:
            tasks = []
        if not isinstance(tasks, list):
            raise RuntimeError("task file must contain a JSON array")
        self.state.update(last_poll=time.time(), tasks=len(tasks), last_error="")
        processed = self.process(tasks, report)
        if not task_file:
            processed += self.collect_events(report)
        return processed

    def collect_events(self, report: bool) -> int:
        if not self.backend:
            return 0
        collected = 0
        now = datetime.now().astimezone()
        for target in self.backend.event_targets():
            access_control_id = target.get("accessControlId")
            address = str(target.get("ipAddress") or "").strip()
            if access_control_id is None or not address:
                continue
            if self.mock and address not in self.clients:
                # In mock mode, only replay explicitly registered test devices
                # instead of fabricating events for every production controller.
                LOG.info("skip mock event collection for unregistered device=%s", address)
                continue
            client = self.client_for(address)
            last_value = target.get("lastEventTime")
            last_time = parse_event_time(last_value)
            start_time = last_time - timedelta(minutes=2) if last_time else now - timedelta(hours=1)
            position = 0
            latest_time = last_time
            while True:
                try:
                    payload = client.search_events(start_time, now, position=position, max_results=50)
                except Exception as exc:
                    LOG.exception("event collection failed device=%s", address)
                    self.state.update(last_error=str(exc))
                    break
                container = payload.get("AcsEvent") or payload
                events = container.get("InfoList") or container.get("EventList") or []
                if not isinstance(events, list):
                    events = []
                if not report:
                    LOG.info("dry-run event collection device=%s events=%d", address, len(events))
                    break
                for item in events:
                    if not isinstance(item, dict):
                        continue
                    normalized = normalize_open_event(item, target, now)
                    if not normalized:
                        continue
                    try:
                        self.backend.report_event(normalized)
                        collected += 1
                        item_time = parse_event_time(normalized.get("eventTime"))
                        if item_time and (latest_time is None or latest_time < item_time):
                            latest_time = item_time
                    except Exception as exc:
                        LOG.exception("failed to report door event device=%s serial=%s",
                                      address, item.get("serialNo"))
                        self.state.update(last_error=str(exc))
                if len(events) < 50:
                    break
                position += len(events)
            if report and latest_time and latest_time != last_time:
                try:
                    self.backend.update_event_cursor(int(access_control_id), latest_time)
                except Exception as exc:
                    LOG.exception("failed to update event cursor device=%s", address)
                    self.state.update(last_error=str(exc))
        if collected:
            self.state.update(results=self.state.results + collected, last_success=time.time())
        return collected

    def run(self, task_file: Path | None, once: bool, report: bool) -> None:
        while not SERVICE_STOP.is_set():
            try:
                processed = self.poll_once(task_file, report)
                LOG.info("poll complete tasks=%d processed=%d", self.state.tasks, processed)
            except Exception as exc:
                self.state.update(last_poll=time.time(), last_error=str(exc))
                LOG.exception("poll failed")
            if once or task_file:
                return
            SERVICE_STOP.wait(self.config.interval)


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Standalone 58manager door synchronization worker")
    parser.add_argument("--backend-url", default=os.getenv("DOOR_BACKEND_URL", "http://localhost:8080/api"))
    parser.add_argument("--api-key", default=os.getenv("DOOR_SERVICE_API_KEY", "your-api-key-here"))
    parser.add_argument("--device-username", default=os.getenv("DOOR_USERNAME", "admin"))
    parser.add_argument("--device-password", default=os.getenv("DOOR_PASSWORD", ""))
    parser.add_argument("--interval", type=float, default=30)
    parser.add_argument("--timeout", type=float, default=15)
    parser.add_argument("--task-file", type=Path)
    parser.add_argument("--mock", action="store_true", help="use an in-memory mock device and skip backend polling")
    parser.add_argument("--once", action="store_true", help="poll once and exit")
    parser.add_argument("--apply", action="store_true", help="report results and permit device writes")
    parser.add_argument("--verify-tls", action="store_true", help="verify controller TLS certificates")
    parser.add_argument("--security", default=os.getenv("DOOR_SECURITY", ""))
    parser.add_argument("--iv", default=os.getenv("DOOR_IV", ""))
    parser.add_argument("--face-token", default=os.getenv("DOOR_FACE_TOKEN", ""))
    parser.add_argument("--health-port", type=int, default=8766)
    parser.add_argument("--no-health", action="store_true")
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
    if not args.mock and not args.device_password:
        LOG.error("--device-password or DOOR_PASSWORD is required for a real controller")
        return 2
    config = ServiceConfig(
        backend_url=args.backend_url,
        api_key=args.api_key,
        device_username=args.device_username,
        device_password=args.device_password,
        interval=args.interval,
        timeout=args.timeout,
        verify_tls=args.verify_tls,
        allow_writes=args.apply,
        security=args.security,
        iv=args.iv,
        face_token=args.face_token,
    )
    state = HealthState()
    health = None if args.no_health else start_health_server(state, args.health_port)

    def stop(_signum: int, _frame: Any) -> None:
        SERVICE_STOP.set()

    signal.signal(signal.SIGINT, stop)
    signal.signal(signal.SIGTERM, stop)
    try:
        DoorSyncWorker(config, args.mock, state).run(args.task_file, args.once, args.apply)
    finally:
        if health:
            health.shutdown()
    return 0 if not state.last_error else 1


if __name__ == "__main__":
    raise SystemExit(main())
