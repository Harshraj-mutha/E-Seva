@echo off
REM ============================================================================
REM  Builds the jar for every microservice (mvn clean package, tests skipped).
REM
REM  Usage:
REM    build.bat          build all jars
REM    build.bat up       build all jars, then run "docker compose up --build -d"
REM ============================================================================
setlocal EnableDelayedExpansion

set "ROOT=%~dp0"
set "SERVICES=EurekaServer ApiGateway AuthService order product"
set "FAILED="

REM Use the installed Maven if it is on PATH, otherwise each module's Maven wrapper
where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
    set "MVN=mvn"
) else (
    set "MVN=mvnw.cmd"
)
echo Using Maven: !MVN!
echo.

for %%S in (%SERVICES%) do (
    echo ============================================================
    echo  Building %%S
    echo ============================================================
    pushd "%ROOT%%%S"
    if "!MVN!"=="mvn" (
        call mvn -q clean package -DskipTests
    ) else (
        call "%ROOT%%%S\mvnw.cmd" -q clean package -DskipTests
    )
    if errorlevel 1 (
        echo [FAILED] %%S
        set "FAILED=!FAILED! %%S"
    ) else (
        for %%J in ("%ROOT%%%S\target\*.jar") do echo [OK] %%S  -^>  %%~nxJ
    )
    popd
    echo.
)

if defined FAILED (
    echo ============================================================
    echo  BUILD FAILED for:!FAILED!
    echo ============================================================
    exit /b 1
)

echo ============================================================
echo  All jars built successfully.
echo ============================================================

if /I "%~1"=="up" (
    echo.
    echo Starting containers with docker compose...
    pushd "%ROOT%"
    docker compose up --build -d
    set "RC=!ERRORLEVEL!"
    popd
    exit /b !RC!
)

exit /b 0
