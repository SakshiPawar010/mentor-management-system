@echo off
echo Stopping all Mentor Management Services...
echo.

echo Stopping Java processes on ports 8761-8088...
for /L %%p in (8761,1,8088) do (
    for /f "tokens=5" %%a in ('netstat -aon ^| findstr :%%p') do (
        taskkill /F /PID %%a 2>nul
    )
)

echo.
echo All services stopped!
echo.
pause
