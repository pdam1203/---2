@echo off
setlocal
cd /d "%~dp0"
echo MySQL on localhost:3306 - Java Web
set "DB_USER=root"
set /p "DB_USER=MySQL username [root]: "
if exist "C:\Program Files\Java\jdk-25.0.4\bin\javac.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.4"
set "SPRING_PROFILES_ACTIVE=lab"
set "SERVER_ADDRESS=127.0.0.1"
powershell.exe -NoProfile -Command "$pw=Read-Host ('MySQL password for '+$env:DB_USER) -AsSecureString; $env:DB_PASSWORD=([pscredential]::new($env:DB_USER,$pw)).GetNetworkCredential().Password; & '.\mvnw.cmd' spring-boot:run; exit $LASTEXITCODE"
if errorlevel 1 pause
