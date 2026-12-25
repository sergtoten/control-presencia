@echo off
rem Ejecutar una vez en cada ordenador: permite que la web abra la aplicacion de fichaje y su lector de QR.
rem Registra los enlaces fichaje:// y fichaje-qr:// solo para tu usuario. No pasan ningun dato al programa.
rem Para deshacerlo: reg delete HKCU\Software\Classes\fichaje /f  (y lo mismo con fichaje-qr)
setlocal
set "KEY=HKCU\Software\Classes\fichaje"
reg add "%KEY%" /ve /d "URL:Fichaje" /f >nul
reg add "%KEY%" /v "URL Protocol" /d "" /f >nul
reg add "%KEY%\shell\open\command" /ve /d "cmd.exe /c \"\"%~dp0fichar.cmd\"\"" /f >nul
set "KEY=HKCU\Software\Classes\fichaje-qr"
reg add "%KEY%" /ve /d "URL:Lector de QR de fichaje" /f >nul
reg add "%KEY%" /v "URL Protocol" /d "" /f >nul
reg add "%KEY%\shell\open\command" /ve /d "cmd.exe /c \"\"%~dp0fichar.cmd\" leer\"" /f >nul
if errorlevel 1 (
    echo No se ha podido activar.
) else (
    echo Listo. La web ya puede abrir la aplicacion de fichaje.
)
if not "%~1"=="sin-pausa" pause
