@echo off
rem Starts the ServeOS website. Start the backend first. Press Ctrl+C to stop.
setlocal
set "PATH=C:\Program Files\nodejs;%PATH%"
cd /d "%~dp0frontend"
if not exist node_modules call npm ci || exit /b 1
call npm run dev
