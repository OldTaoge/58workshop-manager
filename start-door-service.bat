@echo off
setlocal
echo ========================================
echo 58manager door sync service
echo ========================================
echo.

cd /d "%~dp0middleware"
if errorlevel 1 (
    echo Cannot change to the middleware directory.
    pause
    exit /b 1
)

echo Directory: %CD%
echo Arguments: %*
echo.
echo Real-device mode requires DOOR_PASSWORD. Local mock example:
echo   start-door-service.bat --mock --task-file debug-task.json --apply --once --no-health
echo.

python door_sync_service.py %*
set "EXIT_CODE=%ERRORLEVEL%"
echo.
echo Door service exited with code: %EXIT_CODE%
pause
exit /b %EXIT_CODE%

