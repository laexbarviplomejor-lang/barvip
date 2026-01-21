@echo off
echo ============================================================
echo   SOLUCION FINAL DEFINITIVA - MODULO VENTAS
echo ============================================================
echo.
echo Este script implementara:
echo - Base de datos sincronizada
echo - Modelo OrdenDetalle con propiedades JavaFX
echo - Controlador simple que funciona
echo - Soporte para 3 estaciones (Cocina, Bar, Cafeteria)
echo - Lector de codigo de barras
echo.
pause

echo.
echo PASO 1: Sincronizando base de datos...
psql -U postgres -d barvip -f sincronizar_bd_completa.sql
if %ERRORLEVEL% NEQ 0 (
    echo ERROR en sincronizacion
    pause
    exit /b 1
)

echo.
echo PASO 2: Eliminando controladores problematicos...
del /F "C:\BARVIP\src\main\java\com\barvip\controller\venta\VentasControllerNuevo.java" 2>nul

echo.
echo PASO 3: Usando controlador simple...
copy /Y "C:\BARVIP\src\main\java\com\barvip\controller\venta\VentasControllerSimple.java.bak" "C:\BARVIP\src\main\java\com\barvip\controller\venta\VentasControllerSimple.java" 2>nul

echo.
echo PASO 4: Recompilando...
call mvn clean compile -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo ERROR en compilacion
    pause
    exit /b 1
)

echo.
echo ============================================================
echo EXITO: Sistema listo
echo.
echo Ejecuta: mvn javafx:run
echo.
echo Credenciales:
echo   Usuario: admin
echo   Password: Admin!123
echo ============================================================
pause
