# =========================
# Phone Shop Backend - Full Test Script
# Base URL
$BaseUrl = "http://localhost:8080"

# Admin credentials (SỬA nếu khác)
$AdminUsername = "admin"
$AdminPassword = "adadad"

# Pick a product masp to test detail
$TestMasp = "Sam0"

# Order items (masp must exist)
$OrderItems = @(
  @{ masp = "Sam0"; quantity = 1 },
  @{ masp = "Opp0"; quantity = 2 }
)

# =========================
function Write-Title($t) { Write-Host "`n========== $t ==========`n" }
function Write-OK($t)    { Write-Host "[OK]  $t" -ForegroundColor Green }
function Write-Warn($t)  { Write-Host "[WARN] $t" -ForegroundColor Yellow }
function Write-Fail($t)  { Write-Host "[FAIL] $t" -ForegroundColor Red }

function Invoke-Api {
  param(
    [Parameter(Mandatory=$true)][string]$Method,
    [Parameter(Mandatory=$true)][string]$Url,
    [hashtable]$Headers = $null,
    [object]$BodyObj = $null
  )

  $params = @{
    Method = $Method
    Uri    = $Url
  }
  if ($Headers) { $params.Headers = $Headers }

  if ($null -ne $BodyObj) {
    $json = $BodyObj | ConvertTo-Json -Depth 10
    $params.ContentType = "application/json"
    $params.Body = $json
  }

  try {
    $res = Invoke-RestMethod @params
    return @{ ok=$true; status=200; body=$res; raw=$null }
  } catch {
    $status = $null
    $raw = $null

    try { $status = $_.Exception.Response.StatusCode.value__ } catch { $status = -1 }
    try {
      $reader = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
      $raw = $reader.ReadToEnd()
    } catch {
      $raw = $_.Exception.Message
    }

    return @{ ok=$false; status=$status; body=$null; raw=$raw }
  }
}

# =========================
Write-Title "0) QUICK CHECK - Server is running?"
$ping = Invoke-Api -Method "GET" -Url "$BaseUrl/api/products"
if ($ping.ok) { Write-OK "Server reachable. GET /api/products -> OK" }
else { Write-Fail "Server not ready or endpoint blocked. Status=$($ping.status). Details: $($ping.raw)"; exit 1 }

# =========================
Write-Title "1) PRODUCTS (Public)"
$r1 = Invoke-Api -Method "GET" -Url "$BaseUrl/api/products"
if ($r1.ok -and $r1.body) {
  $count = $r1.body.Count
  Write-OK "GET /api/products returned $count products"
} else {
  Write-Fail "GET /api/products failed. Status=$($r1.status). $($r1.raw)"
}

$r2 = Invoke-Api -Method "GET" -Url "$BaseUrl/api/products/$TestMasp"
if ($r2.ok -and $r2.body) {
  Write-OK "GET /api/products/$TestMasp -> name='$($r2.body.name)' price='$($r2.body.price)'"
} else {
  Write-Fail "GET /api/products/$TestMasp failed. Status=$($r2.status). $($r2.raw)"
}

# =========================
Write-Title "2) AUTH - Register + Login + /me"
$rand = Get-Random -Minimum 1000 -Maximum 9999
$username = "user$rand"
$password = "123456"

$registerBody = @{
  username = $username
  password = $password
  firstName = "Test"
  lastName  = "User"
  email     = "$username@gmail.com"
}

$reg = Invoke-Api -Method "POST" -Url "$BaseUrl/api/auth/register" -BodyObj $registerBody
if ($reg.ok -and $reg.body.token) {
  Write-OK "REGISTER ok. username=$username"
} else {
  # If username exists or register not available, try login anyway
  Write-Warn "REGISTER failed (maybe already exists or API differs). Status=$($reg.status). Trying LOGIN..."
}

$loginBody = @{ username=$username; password=$password }
$login = Invoke-Api -Method "POST" -Url "$BaseUrl/api/auth/login" -BodyObj $loginBody
if (-not ($login.ok -and $login.body.token)) {
  Write-Fail "LOGIN failed. Status=$($login.status). $($login.raw)"
  exit 1
}
$token = $login.body.token
$headersUser = @{ Authorization = "Bearer $token" }
Write-OK "LOGIN ok. JWT received."

$me = Invoke-Api -Method "GET" -Url "$BaseUrl/api/auth/me" -Headers $headersUser
if ($me.ok -and $me.body.username) {
  Write-OK "/me ok -> username=$($me.body.username), role=$($me.body.role)"
} else {
  Write-Fail "/me failed. Status=$($me.status). $($me.raw)"
  exit 1
}

# =========================
Write-Title "3) ORDERS (User) - Create + My Orders"
$orderBody = @{ items = $OrderItems }

$createOrder = Invoke-Api -Method "POST" -Url "$BaseUrl/api/orders" -Headers $headersUser -BodyObj $orderBody
if ($createOrder.ok) {
  Write-OK "POST /api/orders -> created (check H2: ORDERS & ORDER_ITEMS)"
} else {
  Write-Fail "POST /api/orders failed. Status=$($createOrder.status). $($createOrder.raw)"
}

$myOrders = Invoke-Api -Method "GET" -Url "$BaseUrl/api/orders/me" -Headers $headersUser
if ($myOrders.ok) {
  $n = 0
  try { $n = $myOrders.body.Count } catch { $n = 1 }
  Write-OK "GET /api/orders/me -> returned $n order(s)"
} else {
  Write-Fail "GET /api/orders/me failed. Status=$($myOrders.status). $($myOrders.raw)"
}

# =========================
Write-Title "4) SECURITY - Without token / Wrong role"
$noAuthOrder = Invoke-Api -Method "POST" -Url "$BaseUrl/api/orders" -BodyObj $orderBody
if (-not $noAuthOrder.ok -and ($noAuthOrder.status -eq 401 -or $noAuthOrder.status -eq 403)) {
  Write-OK "POST /api/orders without token blocked as expected (Status=$($noAuthOrder.status))"
} else {
  Write-Warn "POST /api/orders without token NOT blocked as expected. Status=$($noAuthOrder.status)"
}

$userAdmin = Invoke-Api -Method "GET" -Url "$BaseUrl/api/admin/orders" -Headers $headersUser
if (-not $userAdmin.ok -and $userAdmin.status -eq 403) {
  Write-OK "User calling /api/admin/orders -> 403 Forbidden (expected)"
} else {
  Write-Warn "User calling /api/admin/orders unexpected. Status=$($userAdmin.status). $($userAdmin.raw)"
}

# =========================
Write-Title "5) ADMIN (Optional) - Login + Admin Orders"
$adminLoginBody = @{ username=$AdminUsername; password=$AdminPassword }
$adminLogin = Invoke-Api -Method "POST" -Url "$BaseUrl/api/auth/login" -BodyObj $adminLoginBody

if ($adminLogin.ok -and $adminLogin.body.token) {
  $adminToken = $adminLogin.body.token
  $headersAdmin = @{ Authorization = "Bearer $adminToken" }
  Write-OK "Admin login OK."

  $adminOrders = Invoke-Api -Method "GET" -Url "$BaseUrl/api/admin/orders" -Headers $headersAdmin
  if ($adminOrders.ok) {
    $m = 0
    try { $m = $adminOrders.body.Count } catch { $m = 1 }
    Write-OK "GET /api/admin/orders -> returned $m order(s)"
  } else {
    Write-Fail "GET /api/admin/orders failed. Status=$($adminOrders.status). $($adminOrders.raw)"
  }

  # OPTIONAL: Update status (uncomment if your API supports it)
  # $updateBody = @{ status = "SHIPPED" }
  # $update = Invoke-Api -Method "PUT" -Url "$BaseUrl/api/admin/orders/1/status" -Headers $headersAdmin -BodyObj $updateBody
  # if ($update.ok) { Write-OK "PUT /api/admin/orders/1/status -> OK" }
  # else { Write-Warn "PUT status failed. Status=$($update.status). $($update.raw)" }

} else {
  Write-Warn "Admin login failed or admin API not available. Status=$($adminLogin.status). $($adminLogin.raw)"
  Write-Warn "If admin password differs, edit AdminPassword in script."
}

Write-Title "DONE"
Write-Host "Next: open H2 console -> http://localhost:8080/h2-console and run:"
Write-Host "  SELECT * FROM ORDERS;"
Write-Host "  SELECT * FROM ORDER_ITEMS;"
