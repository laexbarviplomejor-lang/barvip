@echo off
cls
echo ========================================
echo  COMPILANDO PROYECTO BARVIP
echo ========================================
echo.
cd C:\BARVIP
call mvn clean compile
echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo  ✅ COMPILACION EXITOSA
    echo ========================================
    echo.
    echo Ahora puedes ejecutar la aplicacion.
    echo El modulo de Ventas deberia cargar sin problemas.
) else (
    echo  ❌ ERRORES EN LA COMPILACION
    echo ========================================
    echo.
    echo Revisa los errores arriba.
)
echo.
pause
