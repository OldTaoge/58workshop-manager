$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http
$base = "http://localhost:8080/api"
$handler = New-Object System.Net.Http.HttpClientHandler
$handler.UseCookies = $true
$handler.CookieContainer = New-Object System.Net.CookieContainer
$client = New-Object System.Net.Http.HttpClient($handler)

$form = New-Object System.Net.Http.StringContent(
    "username=admin&password=Admin%40123",
    [System.Text.Encoding]::UTF8,
    "application/x-www-form-urlencoded"
)
$login = $client.PostAsync("$base/auth/login", $form).GetAwaiter().GetResult()
Write-Output "LOGIN=$([int]$login.StatusCode)"

$meResponse = $client.GetAsync("$base/auth/me").GetAwaiter().GetResult()
$me = $meResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
Write-Output "USER_ID=$($me.data.id)"

$png = [Convert]::FromBase64String(
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/p9sAAAAASUVORK5CYII="
)
$tmp = Join-Path $env:TEMP "avatar-smoke.png"
[IO.File]::WriteAllBytes($tmp, $png)

$multipart = New-Object System.Net.Http.MultipartFormDataContent
$fileContent = New-Object System.Net.Http.ByteArrayContent(,[IO.File]::ReadAllBytes($tmp))
$fileContent.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("image/png")
$multipart.Add($fileContent, "file", "avatar.png")

$uploadResponse = $client.PostAsync("$base/users/$($me.data.id)/avatar", $multipart).GetAwaiter().GetResult()
$upload = $uploadResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
Write-Output "UPLOAD=$($upload.success) URL=$($upload.data.avatarUrl) HTTP=$([int]$uploadResponse.StatusCode)"

$asset = $client.GetAsync("http://localhost:8080" + $upload.data.avatarUrl).GetAwaiter().GetResult()
Write-Output "ASSET=$([int]$asset.StatusCode) TYPE=$($asset.Content.Headers.ContentType) BYTES=$($asset.Content.Headers.ContentLength)"

$meAfterFirst = $client.GetAsync("$base/auth/me").GetAwaiter().GetResult().Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
Write-Output "ME_AFTER_FIRST=$($meAfterFirst | ConvertTo-Json -Compress -Depth 4)"
Write-Output "AVATAR_SOURCE=$($meAfterFirst.data.avatarSource)"

$multipart2 = New-Object System.Net.Http.MultipartFormDataContent
$fileContent2 = New-Object System.Net.Http.ByteArrayContent(,[IO.File]::ReadAllBytes($tmp))
$fileContent2.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("image/png")
$multipart2.Add($fileContent2, "file", "avatar-2.png")
$secondResponse = $client.PostAsync("$base/users/$($me.data.id)/avatar", $multipart2).GetAwaiter().GetResult()
$second = $secondResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
Write-Output "SECOND_UPLOAD=$($second.success) HTTP=$([int]$secondResponse.StatusCode)"

$oldAsset = $client.GetAsync("http://localhost:8080" + $upload.data.avatarUrl).GetAwaiter().GetResult()
Write-Output "OLD_ASSET_AFTER_REPLACE=$([int]$oldAsset.StatusCode)"

$fakePath = Join-Path $env:TEMP "not-an-image.png"
[IO.File]::WriteAllText($fakePath, "this is not an image")
$multipart3 = New-Object System.Net.Http.MultipartFormDataContent
$fileContent3 = New-Object System.Net.Http.ByteArrayContent(,[IO.File]::ReadAllBytes($fakePath))
$fileContent3.Headers.ContentType = [System.Net.Http.Headers.MediaTypeHeaderValue]::Parse("image/png")
$multipart3.Add($fileContent3, "file", "fake.png")
$fakeResponse = $client.PostAsync("$base/users/$($me.data.id)/avatar", $multipart3).GetAwaiter().GetResult()
$fakeBody = $fakeResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
Write-Output "FAKE_IMAGE_REJECTED=$(!$fakeBody.success) HTTP=$([int]$fakeResponse.StatusCode) MESSAGE=$($fakeBody.message)"

Remove-Item -LiteralPath $tmp -Force
Remove-Item -LiteralPath $fakePath -Force
