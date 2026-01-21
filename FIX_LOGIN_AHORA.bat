@echo off
chcp 65001 >nul
echo.
echo ═══════════════════════════════════════════════════════════
echo    RESETEAR CONTRASEÑA DE ADMINISTRADOR
echo ═══════════════════════════════════════════════════════════
echo.

REM Verificar si PostgreSQL está accesible
echo Verificando PostgreSQL...
psql -U postgres -c "SELECT version();" >nul 2>&1
if errorlevel 1 (
    echo ❌ Error: No se puede conectar a PostgreSQL
    echo.
    echo Verifica:
    echo   1. PostgreSQL está instalado
    echo   2. El servicio está corriendo
    echo   3. La contraseña del usuario postgres es correcta
    echo.
    pause
    exit /b 1
)

echo ✅ PostgreSQL accesible
echo.
echo Ejecutando script de reseteo...
echo.

REM Ejecutar script SQL
psql -U postgres -d barvip -f sql\fix_admin_password.sql

if errorlevel 1 (
    echo.
    echo ❌ Error al ejecutar el script
    pause
    exit /b 1
)

echo.
echo ═══════════════════════════════════════════════════════════
echo    ✅ CONTRASEÑA RESETEADA EXITOSAMENTE
echo ═══════════════════════════════════════════════════════════
echo.
echo Ya puedes iniciar sesión con:
echo    Usuario:    admin
echo    Contraseña: admin
echo.
pause
