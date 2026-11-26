# Door WebUI Proxy Progress

## Current State

- Local proxy: `middleware/door_webui_proxy.py`
- Browser entry point: `http://127.0.0.1:5051/doc/index.html`
- Upstream controller: `https://192.168.3.2`
- Transport: browser to proxy over local HTTP; proxy to controller over HTTPS.
- The proxy accepts the controller's self-signed certificate and binds to `127.0.0.1` only.
- The WebUI login page loads successfully through the proxy. Static CSS and JavaScript assets returned HTTP 200 after preserving browser compression negotiation.
- The WebUI session has been established through the proxy. No device write
  operation has been sent.

## Observed Device Information

- WebUI version: `V5.1.23_R0401 build 230427`
- Device type: `5`
- WebUI mode: standard
- Local service component version: `V3.0.7.41`

## Observed Requests Before Login

- `GET /doc/project_config.json`
- `GET /SDK/language`
- `GET /SDK/activateStatus`
- Static resources under `/doc/`

These are discovery observations only. Authentication, user management, access
control, and event APIs still need to be collected after a user signs in.

## Authentication Findings

The WebUI was successfully signed in through the local proxy. No plaintext
password, session identifier, session tag, cookie, challenge, salt, or token
value is stored in this document. The proxy log now redacts these values in
JSON, form, and XML request bodies, headers, and query strings.

The WebUI uses the Hikvision session-login challenge-response protocol, rather
than submitting the plaintext password or relying on browser-managed HTTP
Digest authentication:

1. `GET /ISAPI/Security/sessionLogin/capabilities?username=<username>&random=<random>`
   returns `sessionID`, `challenge`, `iterations`, `isIrreversible`, `salt`,
   `sessionIDVersion`, `isSessionIDValidLongTerm`, and session-tag support.
2. The frontend derives the `<password>` XML value with SHA-256. For
   `isIrreversible=true`: `SHA256(SHA256(username + salt + password) + challenge)`
   followed by SHA-256 again until the returned `iterations` count is reached.
   Otherwise: `SHA256(password) + challenge`, then SHA-256 repeatedly until the
   returned iteration count is reached.
3. `POST /ISAPI/Security/sessionLogin?timeStamp=<epoch-ms>` sends a
   `SessionLogin` XML document containing the username, derived password,
   session ID, long-term-session flag, session-ID version, and, when supported,
   `isNeedSessionTag=true`.
4. Subsequent WebUI requests carry the server-issued `SessionTag` header and
   session cookie. The WebUI keeps the session alive with
   `PUT /ISAPI/Security/sessionHeartbeat` every 30 seconds.

The controller can still return `WWW-Authenticate: Digest` for unauthenticated
generic ISAPI requests, but that is not the WebUI login method used by this
device and firmware.

## Run Instructions

From the repository root:

```powershell
python .\middleware\door_webui_proxy.py --capture-bodies
```

Open `http://127.0.0.1:5051/doc/index.html` in a browser. The proxy records
sanitized request metadata in `middleware/door_proxy_requests.jsonl`.

`--capture-bodies` records text JSON, XML, and form request bodies up to 64 KB.
Password, token, session, challenge, salt, secret, and authorization values are
masked before logging.

The current proxy version also records sanitized response bodies for `/ISAPI/`
and `/SDK/` calls, up to 64 KB per direction. Run the following after each
collection session to update the development contract:

```powershell
python .\middleware\export_door_api_contract.py
```

The resulting `middleware/door_api_contract.json` records endpoint paths,
methods, observed status codes, JSON/XML field shapes, and sanitized request
and response samples.

## Next Collection Steps

1. Sign in through the proxied WebUI.
2. Visit user search, user create or update, user delete, access-control, and
   event-query views using test data only.
3. Review `middleware/door_proxy_requests.jsonl` after each operation and map
   request path, HTTP method, request content type, response status, and body
   shape.
4. Implement the Python middleware against the captured API contract:
   `UPSERT` should create or update a device user; `DELETE` should revoke the
   device user and report the individual result to `/api/door-sync/user-result`.
5. Do not invoke remote door-open, credential reset, firmware, or device
   configuration functions without explicit approval.

## Related Backend Work

- `/api/door-sync/pending` emits per-user `operation: UPSERT | DELETE` tasks.
- A successful `DELETE` result removes its sync record; a failed delete remains
  pending for the next polling cycle.
- The poll endpoint refreshes reservation status first, so temporary door access
  is added at reservation start and removed at reservation completion.
- `POST /api/access-events` requires the door-service API key.
