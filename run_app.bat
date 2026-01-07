@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ==========================================
echo IUC Manager - Setup (Linear Logic)
echo ==========================================

set "BASE_DIR=%~dp0manual_install"
set "TOOLS_DIR=%~dp0.tools"
if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"
set "CSCRIPT=C:\Windows\System32\cscript.exe"

:: ---------------------------------------------------------
:: 1. CHECK MAVEN
:: ---------------------------------------------------------
:CheckMavenHome
:: Check if already installed
for /d %%d in ("%TOOLS_DIR%\apache-maven*") do (
    if exist "%%d\bin\mvn.cmd" set "MAVEN_HOME=%%d"
)
if defined MAVEN_HOME goto :CheckJDK

:: Not found, need to extract
:FindMavenZip
if exist "%BASE_DIR%\apache-maven-*-bin.zip" (
    for %%f in ("%BASE_DIR%\apache-maven-*-bin.zip") do set "MVN_ZIP=%%f"
)

if not defined MVN_ZIP (
    echo [ERROR] Maven BINARY zip not found in 'manual_install'.
    echo Please make sure you downloaded 'apache-maven-*-bin.zip'.
    pause
    exit /b 1
)

echo [INFO] Found Maven Zip: !MVN_ZIP!
echo [INFO] Extracting via VBScript...
"%CSCRIPT%" //Nologo unzip.vbs "!MVN_ZIP!" "%TOOLS_DIR%"

if %errorlevel% neq 0 (
    echo [ERROR] Extraction failed.
    pause
    exit /b 1
)

:: Re-check
for /d %%d in ("%TOOLS_DIR%\apache-maven*") do (
    if exist "%%d\bin\mvn.cmd" set "MAVEN_HOME=%%d"
)

if not defined MAVEN_HOME (
    echo [ERROR] Maven folder not found after extraction.
    pause
    exit /b 1
)

:: ---------------------------------------------------------
:: 2. CHECK JDK
:: ---------------------------------------------------------
:CheckJDK
:: Check if already installed
for /d %%d in ("%TOOLS_DIR%\jdk-*") do (
    if exist "%%d\bin\java.exe" set "JAVA_HOME=%%d"
)
if defined JAVA_HOME goto :Run

:: Not found, need to extract
:FindJDKZip
if exist "%BASE_DIR%\jdk-17*.zip" (
     for %%f in ("%BASE_DIR%\jdk-17*.zip") do set "JDK_ZIP=%%f"
)
if not defined JDK_ZIP (
    :: Fallback
    if exist "%BASE_DIR%\jdk-*.zip" (
         for %%f in ("%BASE_DIR%\jdk-*.zip") do set "JDK_ZIP=%%f"
    )
)

if not defined JDK_ZIP (
    echo [ERROR] JDK zip not found in 'manual_install'.
    echo Please make sure you downloaded 'jdk-17...bin.zip'.
    pause
    exit /b 1
)

echo [INFO] Found JDK Zip: !JDK_ZIP!
echo [INFO] Extracting via VBScript...
"%CSCRIPT%" //Nologo unzip.vbs "!JDK_ZIP!" "%TOOLS_DIR%"

if %errorlevel% neq 0 (
    echo [ERROR] Extraction failed.
    pause
    exit /b 1
)

:: Re-check
for /d %%d in ("%TOOLS_DIR%\jdk-*") do (
    if exist "%%d\bin\java.exe" set "JAVA_HOME=%%d"
)

if not defined JAVA_HOME (
    echo [ERROR] JDK folder not found after extraction.
    pause
    exit /b 1
)

:: ---------------------------------------------------------
:: 3. RUN
:: ---------------------------------------------------------
:Run
echo.
echo [OK] Ready.
echo Java: !JAVA_HOME!
echo Maven: !MAVEN_HOME!

set "PATH=!MAVEN_HOME!\bin;!JAVA_HOME!\bin;%PATH%"

echo.
echo Starting Application...
call mvn javafx:run
pause
