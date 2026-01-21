@echo off
chcp 65001 > nul
cls
echo ========================================
echo 🚀 COMPILAR Y EJECUTAR - TERMINAL 1
echo Sistema BARVIP Multiterminal
echo ========================================
echo.

echo 📦 Paso 1: Limpiando compilaciones anteriores...
call mvn clean

if %ERRORLEVEL% NEQ 0 (
    echo ❌ Error en limpieza
    goto :error
)

echo.
echo ⚙️ Paso 2: Compilando proyecto...
call mvn compile

if %ERRORLEVEL% NEQ 0 (
    echo ❌ Error en compilación
    goto :error
)

echo.
echo ✅ Compilación exitosa
echo.
echo ¿Deseas ejecutar el sistema ahora? (S/N)
set /p ejecutar=

if /i "%ejecutar%"=="S" (
    echo.
    echo 🚀 Ejecutando BARVIP...
    echo.
    call mvn javafx:run
)

goto :fin

:error
echo.
echo ========================================
echo ❌ ERROR EN EL PROCESO
echo ========================================
echo.
echo Verifica:
echo   1. Maven está instalado
echo   2. JAVA_HOME está configurado
echo   3. No hay errores de sintaxis en el código
echo.

:fin
echo.
echo Presiona cualquier tecla para salir...
pause >nul
