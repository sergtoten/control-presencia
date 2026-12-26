@echo off
rem Opens the clock-in app. The system must be running (docker compose up -d).
setlocal
cd /d "%~dp0clock-app"

for /d %%J in ("%USERPROFILE%\.jdks\openjdk-27*") do set "JAVA_HOME=%%~J"
if not exist "%JAVA_HOME%\bin\javaw.exe" (
    echo Java 27 not found. Install it or point JAVA_HOME to it.
    pause
    exit /b 1
)

if not "%~1"=="build" if exist "target\lib" if exist "target\classes" goto run

echo Building the app...
set "MVN=%LOCALAPPDATA%\Programs\IntelliJ IDEA\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
if not exist "%MVN%" set "MVN=mvn"
call "%MVN%" -B -q compile dependency:copy-dependencies -DoutputDirectory=target/lib
if errorlevel 1 (
    echo The build failed.
    pause
    exit /b 1
)

:run
if "%~1"=="build" exit /b 0
start "" "%JAVA_HOME%\bin\javaw.exe" --enable-native-access=ALL-UNNAMED -cp "target\classes;target\lib\*" software.ulpgc.presencia.Main %1
