$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$jdk = 'C:\Program Files\Java\jdk-25.0.4'
if (Test-Path "$jdk\bin\javac.exe") {
    $env:JAVA_HOME = $jdk
}
if (-not $env:DB_USER) { $env:DB_USER = 'root' }
if (-not $env:DB_PASSWORD) {
    $password = Read-Host "MySQL password for $env:DB_USER" -AsSecureString
    $env:DB_PASSWORD = ([PSCredential]::new($env:DB_USER, $password)).GetNetworkCredential().Password
}
$env:SPRING_PROFILES_ACTIVE = 'lab'
& "$PSScriptRoot\mvnw.cmd" spring-boot:run
exit $LASTEXITCODE
