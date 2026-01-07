@echo off
echo Attempting to start MySQL Service...
echo This requires Admin rights. If a popup appears, click YES.

:: Try common names for MySQL service
net start MySQL80
if %errorlevel% neq 0 net start MySQL
if %errorlevel% neq 0 net start mysql
if %errorlevel% neq 0 (
    echo [ERROR] Could not start MySQL service automatically.
    echo Please open your "Services" app in Windows and start "MySQL" manually.
) else (
    echo SUCCESS! MySQL service is now running.
)
pause
