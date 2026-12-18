param(
  [int]$BookId = 1,
  [int]$Requests = 50
)

# Test de charge sous PowerShell : N emprunts concurrents sur 3 instances.
$Ports = @(8081, 8083, 8084)

Write-Host "== Load test =="
Write-Host "BookId=$BookId Requests=$Requests"
Write-Host "Ports=$($Ports -join ',')"
Write-Host ""

$jobs = @()

for ($i = 1; $i -le $Requests; $i++) {
  $port = $Ports[$i % 3]
  $url = "http://localhost:$port/api/books/$BookId/borrow"

  $jobs += Start-Job -ScriptBlock {
    param($u)
    try {
      $resp = Invoke-WebRequest -Uri $u -Method POST -UseBasicParsing -TimeoutSec 20
      [PSCustomObject]@{ Status = [int]$resp.StatusCode; Body = $resp.Content }
    } catch {
      if ($_.Exception.Response -ne $null) {
        $status = [int]$_.Exception.Response.StatusCode
        $reader = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
        [PSCustomObject]@{ Status = $status; Body = $reader.ReadToEnd() }
      } else {
        [PSCustomObject]@{ Status = -1; Body = $_.Exception.Message }
      }
    }
  } -ArgumentList $url
}

$results = $jobs | Wait-Job | Receive-Job
$jobs | Remove-Job

$success = @($results | Where-Object { $_.Status -eq 200 })
$conflict = @($results | Where-Object { $_.Status -eq 409 })
$other = @($results | Where-Object { $_.Status -ne 200 -and $_.Status -ne 409 })

Write-Host "== Resultats =="
Write-Host "Success (200):  $($success.Count)"
Write-Host "Conflict (409): $($conflict.Count)"
Write-Host "Other:          $($other.Count)"
Write-Host ""
Write-Host "Prix observes dans les succes :"
$prix = $success | ForEach-Object {
  try { ($_.Body | ConvertFrom-Json).price } catch { $null }
} | Where-Object { $_ -ne $null } | Select-Object -Unique
Write-Host ($prix -join ', ')