@echo off
echo.
echo ═══════════════════════════════════════════════════════════
echo    COMPILANDO BARVIP - Módulo de Pagos Corregido
echo ═══════════════════════════════════════════════════════════
echo.

cd C:\BARVIP

echo Limpiando compilación anterior...
call mvn clean

echo.
echo Compilando proyecto...
call mvn compile

if errorlevel 1 (
    echo.
    echo ❌ ERROR EN LA COMPILACIÓN
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ COMPILACIÓN EXITOSA
echo.
echo ¿Desea ejecutar la aplicación? (S/N)
set /p EJECUTAR="> "

if /i "%EJECUTAR%"=="S" (
    echo.
    echo Ejecutando aplicación...
    echo.
    echo Credenciales:
    echo   Usuario: admin
    echo   Password: admin
    echo.
    call mvn javafx:run
)

echo.
pause
