@echo off
rem Shuts the system down. Data is kept for next time.
cd /d "%~dp0"
docker compose stop
if errorlevel 1 (
    echo Could not shut down. Check that Docker Desktop is running.
    pause
)
