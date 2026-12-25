@echo off
rem Apaga el sistema. Los datos se conservan para la proxima vez.
cd /d "%~dp0"
docker compose stop
if errorlevel 1 (
    echo No se ha podido apagar. Comprueba que Docker Desktop esta abierto.
    pause
)
