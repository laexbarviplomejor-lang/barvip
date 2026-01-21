@echo off
echo ========================================
echo  COMPILANDO BARVIP
echo ========================================
cd C:\BARVIP
call mvn clean compile
echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo  COMPILACION EXITOSA
) else (
    echo  ERRORES EN LA COMPILACION
)
echo ========================================
pause
