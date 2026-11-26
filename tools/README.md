# OIDC token inspector

`oidc-token-inspector.ps1` is a local development utility for confirming the
ITStudio OpenID Connect integration. It reads the discovery document, opens an
authorization-code flow protected with PKCE, exchanges the callback code for
tokens, and calls the advertised `userinfo` endpoint.

Before running it, create or configure an SSO client and allow this redirect
URI exactly:

```text
http://127.0.0.1:8765/callback
```

Run it in PowerShell from the repository root:

```powershell
$env:OIDC_CLIENT_ID = 'your-client-id'
$env:OIDC_CLIENT_SECRET = 'your-client-secret' # Omit for a public client
.\tools\oidc-token-inspector.ps1
```

For a different callback port, use `-Port` and register the resulting redirect
URI in SSO first:

```powershell
.\tools\oidc-token-inspector.ps1 -ClientId 'your-client-id' -Port 8766
```

The tool prints the discovery endpoints, token response, and `userinfo`
response to the local console. Tokens are credentials: do not paste them into
source control, issue trackers, or chat messages.
