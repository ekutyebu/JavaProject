@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo IUC Manager - Total Setup (BITS + TAR)
echo ==========================================

set "TARGET_DIR=%~dp0.tools"
if not exist "%TARGET_DIR%" mkdir "%TARGET_DIR%"

:: ---------------------------------------------------------
:: 1. DOWNLOAD & EXTRACT JDK
:: ---------------------------------------------------------
:JDK
echo.
echo [STEP 1/3] Checking JDK...
:: Check if already extracted
if exist "%TARGET_DIR%\jdk-17.0.12\bin\java.exe" set "LOCAL_JDK=%TARGET_DIR%\jdk-17.0.12" & goto :Maven
if exist "%TARGET_DIR%\jdk-17*\bin\java.exe" for /d %%i in ("%TARGET_DIR%\jdk-17*") do set "LOCAL_JDK=%%i" & goto :Maven

set "JDK_ZIP=%TARGET_DIR%\jdk.zip"
set "JDK_URL=https://download.oracle.com/java/17/latest/jdk-17_windows-x64_bin.zip"

if exist "%JDK_ZIP%" del "%JDK_ZIP%"

echo    [DOWNLOADING] JDK 17... (This makes windows update do the work)
bitsadmin /transfer "GrabJDK" /priority FOREGROUND "%JDK_URL%" "%JDK_ZIP%"

if not exist "%JDK_ZIP%" (
    echo [ERROR] Download failed.
    pause
    exit /b 1
)

echo    [EXTRACTING] JDK...
tar -xf "%JDK_ZIP%" -C "%TARGET_DIR%"
del "%JDK_ZIP%"

for /d %%i in ("%TARGET_DIR%\jdk-17*") do set "LOCAL_JDK=%%i"

:: ---------------------------------------------------------
:: 2. DOWNLOAD & EXTRACT MAVEN
:: ---------------------------------------------------------
:Maven
echo.
echo [STEP 2/3] Checking Maven...
set "MAVEN_VER=3.9.6"
set "MAVEN_NAME=apache-maven-%MAVEN_VER%"
set "MAVEN_HOME=%TARGET_DIR%\%MAVEN_NAME%"
set "MAVEN_BIN=%MAVEN_HOME%\bin"

if exist "%MAVEN_BIN%\mvn.cmd" goto :Run

set "MVN_ZIP=%TARGET_DIR%\maven.zip"
set "MVN_URL=https://dlcdn.apache.org/maven/maven-3/%MAVEN_VER%/binaries/apache-maven-%MAVEN_VER%-bin.zip"

if exist "%MVN_ZIP%" del "%MVN_ZIP%"

echo    [DOWNLOADING] Maven...
bitsadmin /transfer "GrabMaven" /priority FOREGROUND "%MVN_URL%" "%MVN_ZIP%"

if not exist "%MVN_ZIP%" (
    echo [ERROR] Maven download failed.
    pause
    exit /b 1
)

echo    [EXTRACTING] Maven...
tar -xf "%MVN_ZIP%" -C "%TARGET_DIR%"
del "%MVN_ZIP%"

:: ---------------------------------------------------------
:: 3. RUN APP
:: ---------------------------------------------------------
:Run
echo.
echo [STEP 3/3] Launching IUC Manager...
set "JAVA_HOME=%LOCAL_JDK%"
set "PATH=%LOCAL_JDK%\bin;%MAVEN_BIN%;%PATH%"

echo    [EXEC] mvn javafx:run
call mvn javafx:run

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] App crash.
    pause
)
pause
