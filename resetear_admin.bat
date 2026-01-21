@echo off
echo ============================================================
echo   RESETEAR CONTRASENA DE ADMIN - BARVIP
echo ============================================================
echo.
echo Este script restablecera la contrasena del usuario admin
echo Credenciales despues del reset:
echo   Usuario: admin
echo   Contrasena: admin
echo.
pause

echo.
echo Ejecutando script SQL...
echo.

psql -U postgres -d barvip -f resetear_admin.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Contrasena restablecida correctamente
    echo Ya puedes iniciar sesion con: admin / admin
) else (
    echo ERROR: No se pudo restablecer la contrasena
    echo Verifica que PostgreSQL este corriendo
)
echo ============================================================
echo.
pause
