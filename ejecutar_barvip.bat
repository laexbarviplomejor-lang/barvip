@echo off
chcp 65001 >nul
color 0A
title BARVIP - Compilar y Ejecutar

echo.
echo ================================================================
echo     SISTEMA BARVIP - MODULO DE VENTAS CORREGIDO
echo     Fecha: 2026-01-09
echo     Estado: LISTO PARA PRODUCCION
echo ================================================================
echo.

if not exist "pom.xml" (
    echo ERROR: No se encuentra pom.xml
    pause
    exit /b 1
)

echo.
echo MENU DE OPCIONES:
echo ================================================================
echo.
echo    1. Compilar el proyecto
echo    2. Compilar y Ejecutar
echo    3. Solo Ejecutar
echo    4. Ver logs
echo    5. Salir
echo.

set /p opcion="Seleccione una opcion (1-5): "

if "%opcion%"=="1" goto compilar
if "%opcion%"=="2" goto compilar_ejecutar
if "%opcion%"=="3" goto ejecutar
if "%opcion%"=="4" goto logs
if "%opcion%"=="5" goto salir

:compilar
echo.
echo Compilando proyecto...
echo.
call mvn clean compile
pause
goto :EOF

:compilar_ejecutar
echo.
echo Compilando proyecto...
call mvn clean compile
echo.
echo Ejecutando aplicacion...
echo Usuario: admin / Password: admin
echo.
call mvn javafx:run
pause
goto :EOF

:ejecutar
echo.
echo Ejecutando aplicacion...
echo Usuario: admin / Password: admin
echo.
call mvn javafx:run
pause
goto :EOF

:logs
if exist "logs\barvip.log" (
    type logs\barvip.log
) else (
    echo No hay logs disponibles
)
pause
goto :EOF

:salir
exit /b 0
