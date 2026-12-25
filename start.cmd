@echo off
rem Arranca todo con un doble clic (Windows). Para apagarlo: stop.cmd. Hace falta Docker Desktop abierto y Java 27.
rem Ademas registra, solo para tu usuario, el enlace fichaje:// que usa el boton "Fichar" de la web.
setlocal
cd /d "%~dp0"

docker info >nul 2>&1
if errorlevel 1 (
    echo Abre Docker Desktop, espera a que arranque y vuelve a ejecutar este archivo.
    pause
    exit /b 1
)

if not exist .env copy .env.example .env >nul

echo Levantando el sistema. La primera vez tarda varios minutos...
docker compose up -d --build
if errorlevel 1 (
    echo No se ha podido levantar el sistema.
    pause
    exit /b 1
)

echo Preparando la aplicacion de fichaje...
call "%~dp0fichar.cmd" compilar
if not errorlevel 1 call "%~dp0activar-boton-fichaje.cmd" sin-pausa

echo Esperando a que los servicios respondan...
for /l %%I in (1,1,60) do (
    curl -s -o nul -w "%%{http_code}" http://127.0.0.1:8080/api/organizations | findstr 401 >nul && goto ready
    timeout /t 2 /nobreak >nul
)
echo Los servicios tardan mas de lo normal. Recarga la pagina dentro de un momento.

:ready
start "" http://localhost:8080
