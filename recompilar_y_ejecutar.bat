@echo off
echo ============================================================
echo   RECOMPILAR Y EJECUTAR BARVIP
echo ============================================================
echo.
echo Recompilando proyecto...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: No se pudo compilar el proyecto
    pause
    exit /b 1
)

echo.
echo Compilacion exitosa!
echo.
echo Iniciando aplicacion...
echo.

call mvn javafx:run

pause
