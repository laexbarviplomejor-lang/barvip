@echo off
chcp 65001 > nul
echo === COMPILANDO PROYECTO BAR VIP ===
cd /d C:\BARVIP
call mvn clean compile -q

if errorlevel 1 (
    echo ? ERROR en compilacion
    pause
    exit /b 1
)

echo ? Compilacion exitosa
echo.

echo === COMPILANDO PRUEBA ===
javac -cp "target\classes;target\dependency\*" TestVentasClean.java

if errorlevel 1 (
    echo ? ERROR compilando prueba
    pause
    exit /b 1
)

echo ? Prueba compilada
echo.

echo === EJECUTANDO PRUEBA ===
echo [Presiona Ctrl+C para salir]
java -cp ".;target\classes;target\dependency\*" TestVentasClean

pause
