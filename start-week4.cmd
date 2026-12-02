@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $s=Get-Service MySQL80; if ($s.Status -ne 'Running') { $p=Start-Process powershell.exe -Verb RunAs -ArgumentList '-NoProfile -Command Start-Service -Name MySQL80 -ErrorAction Stop' -Wait -PassThru; if ($p.ExitCode -ne 0) { throw 'MySQL80 could not be started.' }; $s.WaitForStatus('Running',[TimeSpan]::FromSeconds(30)) }; Write-Host 'MySQL80 is running.'"
if errorlevel 1 goto failed
if exist "C:\Program Files\Java\jdk-25.0.4\bin\javac.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.4"
if not defined DB_USER set "DB_USER=root"
set "SPRING_PROFILES_ACTIVE=lab"
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; if (-not $env:DB_PASSWORD) { $password=Read-Host ('MySQL password for '+$env:DB_USER) -AsSecureString; $env:DB_PASSWORD=([PSCredential]::new($env:DB_USER,$password)).GetNetworkCredential().Password }; & '.\mvnw.cmd' spring-boot:run; exit $LASTEXITCODE"
if not errorlevel 1 exit /b 0
:failed
echo The lab did not start. Please check the message above.
pause
exit /b 1
