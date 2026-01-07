@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo IUC Manager - Database Setup
echo ==========================================

:: Set paths variables from run_app.bat logic
set "TOOLS_DIR=%~dp0.tools"

:: 1. Find Dependencies (re-using logic to be safe)
for /d %%d in ("%TOOLS_DIR%\jdk-*") do if exist "%%d\bin\java.exe" set "JAVA_HOME=%%d"
for /d %%d in ("%TOOLS_DIR%\apache-maven*") do if exist "%%d\bin\mvn.cmd" set "MAVEN_HOME=%%d"

set "PATH=%MAVEN_HOME%\bin;%JAVA_HOME%\bin;%PATH%"

echo Compiling Setup Utility...
call mvn compile
if %errorlevel% neq 0 (
    echo Compilation Failed.
    pause
    exit /b 1
)

echo.
echo Running Setup...
echo Please ensure your MySQL Server is running!
echo.
call mvn exec:java -Dexec.mainClass="com.iuc.manager.util.DBSetup"

pause
