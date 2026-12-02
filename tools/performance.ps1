param([string]$Url = 'http://localhost:8080/')
$ErrorActionPreference = 'Stop'
$cli = Get-Command lighthouse -ErrorAction SilentlyContinue
if (-not $cli) { throw 'Install the Lighthouse CLI (npm install -g lighthouse), or use Chrome DevTools > Lighthouse.' }
$folder = Join-Path (Split-Path $PSScriptRoot) 'target/lighthouse'
New-Item -ItemType Directory -Path $folder -Force | Out-Null
foreach ($device in 'desktop','mobile') {
    $base = Join-Path $folder $device
    $options = @($Url,'--only-categories=performance','--output=json','--output=html',"--output-path=$base",'--chrome-flags=--headless')
    if ($device -eq 'desktop') { $options += '--preset=desktop' }
    & $cli @options
    if ($LASTEXITCODE -ne 0) { throw "Audit failed for $device" }
    $report = Get-Content "$base.report.json" -Encoding UTF8 -Raw | ConvertFrom-Json
    if ($report.runtimeError) { throw $report.runtimeError.message }
    $audits = $report.audits.PSObject.Properties.Value
    $cost = $audits | ForEach-Object {
        $ms = [double]$_.details.overallSavingsMs
        if ($_.metricSavings.LCP -gt $ms) { $ms = [double]$_.metricSavings.LCP }
        if ($ms -gt 0) { [pscustomobject]@{ Audit = $_.title; EstimatedSavingsMs = $ms } }
    } | Sort-Object EstimatedSavingsMs -Descending | Select-Object -First 2
    Write-Output ("{0}: {1}/100, LCP {2}, TBT {3}" -f $device, [Math]::Round($report.categories.performance.score * 100), $report.audits.'largest-contentful-paint'.displayValue, $report.audits.'total-blocking-time'.displayValue)
    $cost | Format-Table
}
Write-Output "Reports: $folder"
