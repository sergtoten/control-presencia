@echo off
rem Abre la aplicacion de fichaje. El sistema tiene que estar levantado (docker compose up -d).
setlocal
cd /d "%~dp0clock-app"

for /d %%J in ("%USERPROFILE%\.jdks\openjdk-27*") do set "JAVA_HOME=%%~J"
if not exist "%JAVA_HOME%\bin\javaw.exe" (
    echo No encuentro Java 27. Instalalo o apunta JAVA_HOME a el.
    pause
    exit /b 1
)

if not "%~1"=="compilar" if exist "target\lib" if exist "target\classes" goto run

echo Compilando la aplicacion...
set "MVN=%LOCALAPPDATA%\Programs\IntelliJ IDEA\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
if not exist "%MVN%" set "MVN=mvn"
call "%MVN%" -B -q compile dependency:copy-dependencies -DoutputDirectory=target/lib
if errorlevel 1 (
    echo No se ha podido compilar.
    pause
    exit /b 1
)

:run
if "%~1"=="compilar" exit /b 0
start "" "%JAVA_HOME%\bin\javaw.exe" --enable-native-access=ALL-UNNAMED -cp "target\classes;target\lib\*" software.ulpgc.presencia.Main %1
