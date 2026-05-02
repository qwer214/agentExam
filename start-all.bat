@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
set "ROOT_DIR=%~dp0"
set "CLOUDFLARED_EXE=%ROOT_DIR%cloudflare\cloudflared.exe"
set "TUNNEL_LOG=%TEMP%\onlineexam-cloudflared.log"
set "TUNNEL_URL="

echo Starting full-stack application...

REM Check if required directories exist
if not exist "redis" (
    echo Error: redis directory not found
    pause
    exit /b 1
)

if not exist "frontend" (
    echo Error: frontend directory not found
    pause
    exit /b 1
)

if not exist "backend" (
    echo Error: backend directory not found
    pause
    exit /b 1
)

if not exist "%CLOUDFLARED_EXE%" (
    echo Error: cloudflared executable not found: %CLOUDFLARED_EXE%
    pause
    exit /b 1
)

REM 1. Start Redis
echo Starting Redis...
cd redis
start "Redis Server" redis-server.exe
cd ..

REM Wait for Redis to start
timeout /t 3 /nobreak >nul

REM 2. Start Frontend
echo Installing frontend dependencies and starting dev server...
cd frontend
start "Frontend" cmd /k "npm install && npm run dev"
cd ..

REM Wait for frontend to start installing
timeout /t 10 /nobreak >nul

REM 3. Start Backend
echo Installing backend dependencies and starting Spring Boot...
cd backend
start "Backend" cmd /k "mvn dependency:resolve && mvn spring-boot:run"
cd ..

REM 4. Start Cloudflare quick tunnel
echo Starting Cloudflare quick tunnel...
if exist "%TUNNEL_LOG%" del /f /q "%TUNNEL_LOG%" >nul 2>nul
start "Cloudflare Tunnel" cmd /c ""%CLOUDFLARED_EXE%" tunnel --url http://127.0.0.1:8888 > "%TUNNEL_LOG%" 2>&1"

echo Waiting for temporary tunnel URL...
for /l %%a in (1,1,30) do (
    for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "$content = Get-Content -Path '%TUNNEL_LOG%' -Raw -ErrorAction SilentlyContinue; if($content -match 'https://[a-zA-Z0-9.-]+\.trycloudflare\.com'){ $matches[0] }"`) do (
        set "TUNNEL_URL=%%i"
    )
    if defined TUNNEL_URL goto :tunnel_ready
    timeout /t 1 /nobreak >nul
)
goto :tunnel_not_ready

:tunnel_ready
echo Tunnel URL: !TUNNEL_URL!
for /f "usebackq delims=" %%i in (`powershell -NoProfile -Command "[uri]::EscapeDataString('!TUNNEL_URL!')"`) do set "ENCODED_TUNNEL_URL=%%i"
start "" "http://localhost:3000/tunnel-bridge.html?tunnel_url=!ENCODED_TUNNEL_URL!"
goto :continue_start

:tunnel_not_ready
echo Warning: tunnel URL not detected within timeout. Check log: %TUNNEL_LOG%

:continue_start
echo All services started successfully!
echo.
echo Service Information:
echo   - Redis: running in redis directory
echo   - Frontend: running in new command window
echo   - Backend: running in new command window
if defined TUNNEL_URL (
echo   - Cloudflare Tunnel: !TUNNEL_URL!
) else (
echo   - Cloudflare Tunnel: started, URL pending (see %TUNNEL_LOG%)
)
echo.
echo Please visit: http://localhost:3000
echo.
endlocal
exit /b 0