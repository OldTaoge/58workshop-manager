@echo off
setlocal
echo ========================================
echo 58manager door test WebUI
echo ========================================
echo.
cd /d "%~dp0middleware"
if errorlevel 1 (
    echo Cannot change to the middleware directory.
    pause
    exit /b 1
)

if "%~1"=="" (
    echo Starting local mock mode at http://127.0.0.1:8780
    python door_debug_webui.py --mock
) else (
    python door_debug_webui.py %*
)
set "EXIT_CODE=%ERRORLEVEL%"
echo.
echo WebUI exited with code: %EXIT_CODE%
pause
exit /b %EXIT_CODE%
