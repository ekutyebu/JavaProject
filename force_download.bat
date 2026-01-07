@echo off
setlocal
cd /d "%~dp0"

echo ==========================================
echo IUC Manager - Emergency Downloader
echo ==========================================

set "TOOLS_DIR=%~dp0manual_install"
if not exist "%TOOLS_DIR%" mkdir "%TOOLS_DIR%"

set "URL=https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse"
set "FILE=%TOOLS_DIR%\jdk.zip"
set "POWERSHELL=C:\Windows\System32\WindowsPowerShell\v1.0\powershell.exe"

if exist "%FILE%" del "%FILE%"

echo [ATTEMPT 1] Trying BITSAdmin...
bitsadmin /transfer "DownloadJDK" /download /priority normal "%URL%" "%FILE%"

if exist "%FILE%" (
    echo [SUCCESS] Downloaded via BITS.
    goto :Maven
)

echo [ATTEMPT 2] Trying PowerShell (Absolute Path)...
"%POWERSHELL%" -NoProfile -Command "$web = New-Object Net.WebClient; $web.DownloadFile('%URL%', '%FILE%')"

if exist "%FILE%" (
    echo [SUCCESS] Downloaded via PowerShell.
    goto :Maven
)

echo [FAIL] All download methods failed.
pause
exit /b 1

:Maven
set "M_URL=https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
set "M_FILE=%TOOLS_DIR%\maven.zip"

echo.
echo Downloading Maven...
echo [ATTEMPT 1] Trying BITSAdmin...
bitsadmin /transfer "DownloadMaven" /download /priority normal "%M_URL%" "%M_FILE%"

if exist "%M_FILE%" goto :Finish

echo [ATTEMPT 2] Trying PowerShell...
"%POWERSHELL%" -NoProfile -Command "$web = New-Object Net.WebClient; $web.DownloadFile('%M_URL%', '%M_FILE%')"

:Finish
if exist "%M_FILE%" (
    echo.
    echo [SUCCESS] Files downloaded to 'manual_install'.
    echo Now run 'run_app.bat' again.
    pause
) else (
    echo [FAIL] Maven download failed.
    pause
)
