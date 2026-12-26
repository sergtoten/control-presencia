@echo off
rem Run once on each computer: lets the web page open the clock-in app and its QR reader.
rem Registers the clockin:// and clockin-qr:// links for your user only. They pass no data to the program.
rem To undo it: reg delete HKCU\Software\Classes\clockin /f  (and the same with clockin-qr)
setlocal
set "KEY=HKCU\Software\Classes\clockin"
reg add "%KEY%" /ve /d "URL:Clock in" /f >nul
reg add "%KEY%" /v "URL Protocol" /d "" /f >nul
reg add "%KEY%\shell\open\command" /ve /d "cmd.exe /c \"\"%~dp0clock-in.cmd\"\"" /f >nul
set "KEY=HKCU\Software\Classes\clockin-qr"
reg add "%KEY%" /ve /d "URL:Clock-in QR reader" /f >nul
reg add "%KEY%" /v "URL Protocol" /d "" /f >nul
reg add "%KEY%\shell\open\command" /ve /d "cmd.exe /c \"\"%~dp0clock-in.cmd\" scan\"" /f >nul
if errorlevel 1 (
    echo Could not enable it.
) else (
    echo Done. The web page can now open the clock-in app.
)
if not "%~1"=="no-pause" pause
