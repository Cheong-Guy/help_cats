$ErrorActionPreference = "Stop"

function Assert-JsonCodeZero {
    param(
        [Parameter(Mandatory = $true)]
        [string]$ResponseText,
        [Parameter(Mandatory = $true)]
        [string]$Name
    )

    $obj = $ResponseText | ConvertFrom-Json
    if ($obj.code -ne 0) {
        throw "$Name failed: code=$($obj.code), msg=$($obj.message)"
    }
    Write-Host "[PASS] $Name"
}

Write-Host "Running smoke checks against local backend..."

$ping = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/ping" -UseBasicParsing
Assert-JsonCodeZero -ResponseText $ping.Content -Name "auth ping"

$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$loginBody = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

$login = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
    -Method POST `
    -Body $loginBody `
    -ContentType "application/json" `
    -WebSession $session `
    -UseBasicParsing
Assert-JsonCodeZero -ResponseText $login.Content -Name "admin login"

$me = Invoke-WebRequest -Uri "http://localhost:8080/api/users/me" -WebSession $session -UseBasicParsing
Assert-JsonCodeZero -ResponseText $me.Content -Name "users me"

$dashboard = Invoke-WebRequest -Uri "http://localhost:8080/api/dashboard/cats" -WebSession $session -UseBasicParsing
Assert-JsonCodeZero -ResponseText $dashboard.Content -Name "dashboard cats"

$logs = Invoke-WebRequest -Uri "http://localhost:8080/api/admin/logs?page=0&size=5" -WebSession $session -UseBasicParsing
Assert-JsonCodeZero -ResponseText $logs.Content -Name "admin logs"

Write-Host "Smoke test completed."

