@echo off
chcp 65001 > nul
cls
echo ================================================
echo 🚀 CONFIGURACIÓN COMPLETA - MÓDULO DE VENTAS
echo Sistema BARVIP Multiterminal
echo ================================================
echo.
echo Este script hará lo siguiente:
echo   1. Actualizar base de datos (tablas + productos)
echo   2. Compilar el proyecto
echo   3. Ejecutar el sistema
echo.
echo Presiona cualquier tecla para continuar...
pause >nul
cls

echo ================================================
echo PASO 1: ACTUALIZAR BASE DE DATOS
echo ================================================
echo.
echo 📊 Creando tablas e insertando productos de prueba...
echo.

psql -U postgres -d barvip -f sql\crear_tablas_ventas.sql

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ ERROR: No se pudo actualizar la base de datos
    echo.
    echo Verifica:
    echo   - PostgreSQL está corriendo
    echo   - La base de datos 'barvip' existe
    echo   - Las credenciales son correctas
    echo.
    goto :error
)

echo.
echo ✅ Base de datos actualizada correctamente
echo.
echo Presiona cualquier tecla para continuar con la compilación...
pause >nul
cls

echo ================================================
echo PASO 2: COMPILAR PROYECTO
echo ================================================
echo.
echo 🔧 Limpiando compilaciones anteriores...
call mvn clean

if %ERRORLEVEL% NEQ 0 (
    echo ❌ Error en limpieza
    goto :error
)

echo.
echo ⚙️ Compilando código fuente...
call mvn compile

if %ERRORLEVEL% NEQ 0 (
    echo ❌ Error en compilación
    echo.
    echo Revisa los errores anteriores y corrige el código.
    goto :error
)

echo.
echo ✅ Compilación exitosa
echo.
echo Presiona cualquier tecla para ejecutar el sistema...
pause >nul
cls

echo ================================================
echo PASO 3: EJECUTAR SISTEMA
echo ================================================
echo.
echo 🚀 Iniciando BARVIP Multiterminal...
echo.
echo Credenciales:
echo   Usuario: admin
echo   Password: admin
echo.
echo Una vez dentro, click en el botón "Ventas" para abrir Terminal 1
echo.
echo PRODUCTOS DE PRUEBA DISPONIBLES:
echo   - TEST-CERVEZA-001     (Cerveza Pilsener - $1.50)
echo   - TEST-HAMBURGUESA-001 (Hamburguesa - $5.50)
echo   - TEST-CAFE-001        (Café Americano - $1.75)
echo   - TEST-COCTEL-001      (Margarita - $6.00)
echo   - TEST-NACHOS-001      (Nachos - $3.50)
echo.
echo ================================================
echo.

call mvn javafx:run

goto :fin

:error
echo.
echo ================================================
echo ❌ ERROR EN LA CONFIGURACIÓN
echo ================================================
echo.
echo El proceso se detuvo por un error.
echo Revisa los mensajes anteriores para más detalles.
echo.
echo SOLUCIONES COMUNES:
echo.
echo 1. PostgreSQL no está corriendo:
echo    - Abre services.msc
echo    - Busca "postgresql"
echo    - Inicia el servicio
echo.
echo 2. Base de datos no existe:
echo    - Abre pgAdmin
echo    - Crea la base de datos 'barvip'
echo    - Vuelve a ejecutar este script
echo.
echo 3. Error de compilación:
echo    - Revisa los errores de Java
echo    - Verifica que todos los imports estén correctos
echo    - Ejecuta: mvn clean compile
echo.

:fin
echo.
echo ================================================
echo Presiona cualquier tecla para salir...
pause >nul
