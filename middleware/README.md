# Door WebUI Proxy

Use the local reverse proxy when a door controller exposes only HTTPS with a self-signed certificate:

```powershell
python .\middleware\door_webui_proxy.py
```

Open `http://127.0.0.1:5051` in a browser. The proxy forwards requests to
`https://192.168.3.2`, accepts its self-signed certificate, and binds only to
the local machine.

The upstream request preserves normal browser headers and bodies. Only the
upstream `Host` header and local `Origin`/`Referer` values are adjusted so the
device receives the same request shape it would see from a direct browser.

Use `--target https://<device-ip>` or `--port <port>` to override defaults.
Request metadata is saved to `middleware/door_proxy_requests.jsonl`; cookie and
authorization header values are redacted. The proxy does not support WebSocket
upgrades.

Add `--capture-bodies` while exploring the WebUI to capture sanitized request
and response bodies for `/ISAPI/` and `/SDK/` calls. Static resources are not
captured. The proxy masks password, token, session, challenge, salt, cookie,
and authorization values before writing the log. Captures are limited to 64 KiB
per direction by default; set `--capture-limit <bytes>` when needed.

After collecting the target workflow, export a development-ready API contract:

```powershell
python .\middleware\export_door_api_contract.py
```

This writes `middleware/door_api_contract.json` and the developer-facing
`middleware/door_api_contract.md`. Each endpoint includes observed status
codes, query parameters, request/response content types, inferred JSON/XML
field shapes, and sanitized payload samples.

## Standalone sync service

`door_sync_service.py` is an independently runnable worker. It polls the
backend queue, logs into each controller with the Hikvision challenge-response
protocol, and reports per-user results. An UPSERT first writes the device user;
when the backend task includes `avatarUrl`, it then downloads the image and
enrolls it through the device face library. Relative avatar URLs are resolved
against the backend host; external OIDC image URLs are downloaded without
sending the door-service API key. Real device writes are disabled unless
`--apply` is supplied. The mock mode is safe for local end-to-end debugging:

For Hikvision firmware that distinguishes creation from update, the worker
searches by `employeeNo`, uses `POST /ISAPI/AccessControl/UserInfo/Record` for
new users and `PUT /ISAPI/AccessControl/UserInfo/Modify` for existing users;
it retries the alternate operation on a device-side 400/409 response.

```powershell
python -m pip install -r .\middleware\requirements.txt
python .\middleware\door_sync_service.py --mock --task-file .\middleware\debug-task.json --apply --once --no-health
```

For a read-only real-device check, provide the controller credentials and omit
`--apply`:

```powershell
$env:DOOR_PASSWORD = 'device-password'
python .\middleware\door_sync_service.py --device-username admin --once
```

To poll the deployed backend, set `DOOR_BACKEND_URL` and
`DOOR_SERVICE_API_KEY`, then run without `--mock`. The health endpoint is
`http://127.0.0.1:8766/health` by default. User write requests from the WebUI
include device-specific `security` and `iv` parameters; pass those values
explicitly when testing writes, and never commit them.

## Local test WebUI

The single-device test console is served by `door_debug_webui.py`. It binds to
localhost, keeps the device password in memory, and starts in read-only mode
for real devices:

```powershell
python .\middleware\door_debug_webui.py --mock
```

Open `http://127.0.0.1:8780`. Switch to **真实设备** and provide the address,
username, and password for a read-only check. Real writes additionally require
starting the process with `--allow-writes` and enabling the page switch:

```powershell
$env:DOOR_PASSWORD = 'device-password'
python .\middleware\door_debug_webui.py `
  --address 192.168.3.2 `
  --device-username admin `
  --device-password $env:DOOR_PASSWORD `
  --allow-writes
```

The page's `security` and `iv` fields are optional and are never written to a
file. Use the mock mode first to validate the complete UI flow.

The user test panel also accepts a JPG/PNG face image (maximum 5 MiB). In mock
mode the image is kept in memory and the user list shows `已登记`. On a real
controller the worker sends a multipart request to
`/ISAPI/Intelligent/FDLib/FDSetUp`; if this firmware requires a temporary face
token, enter it in the advanced `face token` field. The device's original
response is shown in the WebUI log when its multipart or face-library rules
reject the image.

After refreshing the user list, enter the user's employee number and click
`查看设备人脸`. The WebUI proxies the controller's `faceURL` through the
authenticated device session, so the browser does not need direct access to
the controller or its credentials. Mock mode serves the image uploaded during
the current process session.
