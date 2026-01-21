@echo off
chcp 65001 > nul
echo.
echo ═══════════════════════════════════════════════════════════
echo   🚀 MIGRACIÓN A NUEVA ARQUITECTURA DE VENTAS
echo ═══════════════════════════════════════════════════════════
echo.
echo Este script va a:
echo   1. Ejecutar el nuevo esquema de base de datos
echo   2. Configurar terminales y destinos
echo   3. Preparar el sistema para la nueva arquitectura
echo.
echo IMPORTANTE: Asegúrate de tener backup de tu base de datos
echo.
pause

echo.
echo [PASO 1/3] Conectando a PostgreSQL...
psql -U postgres -d barvip -f "sql\ventas_nueva_arquitectura.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Base de datos actualizada correctamente
    echo.
    echo [PASO 2/3] Verificando estructura...
    psql -U postgres -d barvip -c "SELECT codigo, nombre, permite_alcohol, limite_alcohol_por_cliente FROM terminal_config;"
    echo.
    psql -U postgres -d barvip -c "SELECT codigo, nombre, impresora_nombre FROM destinos_preparacion;"
    echo.
    echo ✅ Verificación completada
    echo.
    echo ═══════════════════════════════════════════════════════════
    echo   ✅ MIGRACIÓN COMPLETADA EXITOSAMENTE
    echo ═══════════════════════════════════════════════════════════
    echo.
    echo Próximos pasos:
    echo   1. Compilar el proyecto: mvn clean compile
    echo   2. Ejecutar el sistema: mvn javafx:run
    echo.
) else (
    echo.
    echo ❌ ERROR en la migración
    echo Verifica tu conexión a PostgreSQL y vuelve a intentar
    echo.
)

pause
