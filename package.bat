@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-23"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MAVEN_HOME=C:\Users\ekuty\Desktop\JavaProject\.tools\apache-maven-3.8.9"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

echo ==========================================
echo IUC Manager - Institutional Distribution
echo ==========================================
echo.

:: 1. Verify Java Environment
if not exist "%JAVA_HOME%\bin\jpackage.exe" (
    echo [ERROR] jpackage.exe not found at: %JAVA_HOME%\bin\
    goto :EXIT_BLOCK
)

:: 2. Build the JAR
echo [1/2] Building Application Binaries...
if exist dist rd /s /q dist
if not exist target mkdir target
if not exist dist mkdir dist

:: 2. Build the JAR
call mvn clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Maven build failed.
    goto :EXIT_BLOCK
)

:: 3. Distribution Phase
echo.
echo [2/2] Generating Windows Distribution...
echo (This bundles a private Java runtime - please wait...)

:: Try to find WiX in common locations and add to PATH
set "WIX_PATH=C:\Program Files (x86)\WiX Toolset v3.14\bin"

if not exist "%WIX_PATH%\candle.exe" goto :CHECK_WIX_FALLBACK
set "PATH=%WIX_PATH%;%PATH%"
echo [SUCCESS] WiX 3.14 detected!
goto :FULL_INSTALLER

:CHECK_WIX_FALLBACK
echo [WARNING] WiX 3.14 not found at %WIX_PATH%. Checking other locations...
set "WIX_PATH1=C:\Program Files (x86)\WiX Toolset v3.11\bin"
set "WIX_PATH2=C:\Program Files\WiX Toolset v3.11\bin"
if exist "%WIX_PATH1%\candle.exe" set "PATH=%WIX_PATH1%;%PATH%" && goto :FULL_INSTALLER
if exist "%WIX_PATH2%\candle.exe" set "PATH=%WIX_PATH2%;%PATH%" && goto :FULL_INSTALLER
goto :APP_IMAGE_ONLY

:APP_IMAGE_ONLY
echo [NOTICE] WiX Toolset not found. Creating standalone folder instead...
jpackage --input target --dest dist --name "IUC-Manager" --main-jar manager-1.0-SNAPSHOT.jar --main-class com.iuc.manager.Main --type app-image --vendor "IUC Manager" --description "Institutional Management System" --app-version "1.0.0"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo SUCCESS: Standalone app folder created!
    echo Location: %CD%\dist\IUC-Manager\
    echo Run 'IUC-Manager.exe' inside that folder.
    echo ==========================================
)
goto :EXIT_BLOCK

:FULL_INSTALLER
echo [SUCCESS] WiX detected! Creating single-file EXE installer...
jpackage --input target --dest dist --name "IUC-Manager-Setup" --main-jar manager-1.0-SNAPSHOT.jar --main-class com.iuc.manager.Main --type exe --win-shortcut --win-menu --vendor "IUC Manager" --description "Institutional Management System" --app-version "1.0.0"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo SUCCESS: Installer Created in 'dist' folder!
    echo Location: %CD%\dist\IUC-Manager-Setup.exe
    echo ==========================================
)
goto :EXIT_BLOCK

:EXIT_BLOCK
echo.
pause
exit /b
