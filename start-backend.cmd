@echo off
rem Starts the ServeOS database and backend. Press Ctrl+C to stop the backend.
setlocal
for /d %%D in ("C:\Program Files\Eclipse Adoptium\jdk-21*") do set "JAVA_HOME=%%~D"
cd /d "%~dp0"
docker compose up -d --wait || exit /b 1
cd backend
call .\mvnw.cmd spring-boot:run
