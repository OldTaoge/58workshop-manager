[CmdletBinding()]
param(
    [string]$ClientId = $env:OIDC_CLIENT_ID,
    [string]$ClientSecret = $env:OIDC_CLIENT_SECRET,
    [ValidateRange(1024, 65535)]
    [int]$Port = 8765,
    [string]$DiscoveryUrl = 'https://sso.itouc.cn/realms/ITStudio/.well-known/openid-configuration',
    [switch]$NoBrowser
)

$ErrorActionPreference = 'Stop'

function Get-UrlSafeRandomString {
    param([int]$ByteLength)

    $bytes = New-Object byte[] $ByteLength
    $random = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $random.GetBytes($bytes)
    } finally {
        $random.Dispose()
    }

    return [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
}

function Get-Sha256Base64Url {
    param([string]$Value)

    $sha256 = [System.Security.Cryptography.SHA256]::Create()
    try {
        $hash = $sha256.ComputeHash([System.Text.Encoding]::ASCII.GetBytes($Value))
    } finally {
        $sha256.Dispose()
    }

    return [Convert]::ToBase64String($hash).TrimEnd('=').Replace('+', '-').Replace('/', '_')
}

function Write-CallbackResponse {
    param(
        [System.Net.HttpListenerResponse]$Response,
        [int]$StatusCode,
        [string]$Message
    )

    $Response.StatusCode = $StatusCode
    $Response.ContentType = 'text/html; charset=utf-8'
    $body = "<html><body><p>$Message</p></body></html>"
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($body)
    $Response.ContentLength64 = $bytes.Length
    $Response.OutputStream.Write($bytes, 0, $bytes.Length)
    $Response.Close()
}

if ([string]::IsNullOrWhiteSpace($ClientId)) {
    throw 'ClientId is required. Pass -ClientId or set OIDC_CLIENT_ID.'
}

if (-not [System.Net.HttpListener]::IsSupported) {
    throw 'HttpListener is not supported in this PowerShell environment.'
}

$configuration = Invoke-RestMethod -Uri $DiscoveryUrl -Method Get
$requiredFields = @('issuer', 'authorization_endpoint', 'token_endpoint', 'userinfo_endpoint')
foreach ($field in $requiredFields) {
    if ([string]::IsNullOrWhiteSpace([string]$configuration.$field)) {
        throw "OIDC discovery document does not include '$field'."
    }
}

$redirectUri = "http://127.0.0.1:$Port/callback"
$state = Get-UrlSafeRandomString -ByteLength 32
$codeVerifier = Get-UrlSafeRandomString -ByteLength 64
$codeChallenge = Get-Sha256Base64Url -Value $codeVerifier

Add-Type -AssemblyName System.Web
$query = [System.Web.HttpUtility]::ParseQueryString([string]::Empty)
$query['client_id'] = $ClientId
$query['redirect_uri'] = $redirectUri
$query['response_type'] = 'code'
$query['scope'] = 'openid profile email'
$query['state'] = $state
$query['code_challenge'] = $codeChallenge
$query['code_challenge_method'] = 'S256'

$authorizationUri = [System.UriBuilder]::new($configuration.authorization_endpoint)
$authorizationUri.Query = $query.ToString()

Write-Host "Issuer: $($configuration.issuer)"
Write-Host "Authorization endpoint: $($configuration.authorization_endpoint)"
Write-Host "Token endpoint: $($configuration.token_endpoint)"
Write-Host "Userinfo endpoint: $($configuration.userinfo_endpoint)"
Write-Host ""
Write-Host "Register this redirect URI in the SSO client before continuing: $redirectUri"
Write-Host 'Waiting for the browser callback...'

$listener = [System.Net.HttpListener]::new()
$listener.Prefixes.Add("http://127.0.0.1:$Port/")
$listener.Start()

try {
    if (-not $NoBrowser) {
        Start-Process $authorizationUri.Uri.AbsoluteUri
    } else {
        Write-Host "Open this URL in a browser:`n$($authorizationUri.Uri.AbsoluteUri)"
    }

    do {
        $context = $listener.GetContext()
        if ($context.Request.Url.AbsolutePath -ne '/callback') {
            Write-CallbackResponse -Response $context.Response -StatusCode 404 -Message 'Not found.'
            continue
        }

        $returnedState = $context.Request.QueryString['state']
        $error = $context.Request.QueryString['error']
        $code = $context.Request.QueryString['code']

        if ($error) {
            Write-CallbackResponse -Response $context.Response -StatusCode 400 -Message 'Authorization was not completed. Return to PowerShell for details.'
            throw "OIDC authorization failed: $error $($context.Request.QueryString['error_description'])"
        }

        if ($returnedState -ne $state) {
            Write-CallbackResponse -Response $context.Response -StatusCode 400 -Message 'Invalid authorization response. Return to PowerShell.'
            throw 'OIDC state validation failed.'
        }

        if ([string]::IsNullOrWhiteSpace($code)) {
            Write-CallbackResponse -Response $context.Response -StatusCode 400 -Message 'Missing authorization code. Return to PowerShell.'
            throw 'OIDC callback did not include an authorization code.'
        }

        Write-CallbackResponse -Response $context.Response -StatusCode 200 -Message 'Authentication completed. You may close this window and return to PowerShell.'
        break
    } while ($true)
} finally {
    $listener.Stop()
    $listener.Close()
}

$tokenRequest = @{
    grant_type = 'authorization_code'
    code = $code
    redirect_uri = $redirectUri
    code_verifier = $codeVerifier
}

$tokenHeaders = @{}
if (-not [string]::IsNullOrWhiteSpace($ClientSecret)) {
    $clientCredentials = [System.Text.Encoding]::ASCII.GetBytes("${ClientId}:${ClientSecret}")
    $tokenHeaders['Authorization'] = 'Basic ' + [Convert]::ToBase64String($clientCredentials)
} else {
    $tokenRequest['client_id'] = $ClientId
}

$tokens = Invoke-RestMethod -Uri $configuration.token_endpoint -Method Post -ContentType 'application/x-www-form-urlencoded' -Headers $tokenHeaders -Body $tokenRequest
if ([string]::IsNullOrWhiteSpace([string]$tokens.access_token) -or [string]::IsNullOrWhiteSpace([string]$tokens.id_token)) {
    throw 'Token endpoint response did not include both access_token and id_token.'
}

$userInfo = Invoke-RestMethod -Uri $configuration.userinfo_endpoint -Method Get -Headers @{ Authorization = "Bearer $($tokens.access_token)" }

Write-Host ""
Write-Host 'Token response (treat these values as credentials):'
$tokens | ConvertTo-Json -Depth 8
Write-Host ""
Write-Host 'Userinfo response:'
$userInfo | ConvertTo-Json -Depth 8
