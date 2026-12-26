@echo off
rem Starts everything with a double click (Windows). To shut it down: stop.cmd. Needs Docker Desktop running and Java 27.
rem It also registers, for your user only, the clockin:// link used by the web page to open the desktop app.
setlocal
cd /d "%~dp0"

docker info >nul 2>&1
if errorlevel 1 (
    echo Open Docker Desktop, wait for it to start and run this file again.
    pause
    exit /b 1
)

if not exist .env copy .env.example .env >nul

echo Starting the system. The first time takes several minutes...
docker compose up -d --build
if errorlevel 1 (
    echo The system could not be started.
    pause
    exit /b 1
)

echo Preparing the clock-in app...
call "%~dp0clock-in.cmd" build
if not errorlevel 1 call "%~dp0enable-clock-button.cmd" no-pause

echo Waiting for the services to respond...
for /l %%I in (1,1,60) do (
    curl -s -o nul -w "%%{http_code}" http://127.0.0.1:8080/api/organizations | findstr 401 >nul && goto ready
    timeout /t 2 /nobreak >nul
)
echo The services are taking longer than usual. Reload the page in a moment.

:ready
start "" http://localhost:8080
