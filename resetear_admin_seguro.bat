@echo off
echo ============================================================
echo   RESETEAR CONTRASENA DE ADMIN (SEGURA) - BARVIP
echo ============================================================
echo.
echo Este script restablecera la contrasena del usuario admin
echo con una contrasena que cumple los requisitos de seguridad
echo.
echo Credenciales despues del reset:
echo   Usuario: admin
echo   Contrasena: Admin123
echo.
echo Requisitos cumplidos:
echo   - 8 caracteres minimo
echo   - Contiene letras
echo   - Contiene numeros
echo.
pause

echo.
echo Ejecutando script SQL...
echo.

psql -U postgres -d barvip -f resetear_admin_seguro.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Contrasena restablecida correctamente
    echo.
    echo Ya puedes iniciar sesion con:
    echo   Usuario: admin
    echo   Contrasena: Admin123
) else (
    echo ERROR: No se pudo restablecer la contrasena
    echo Verifica que PostgreSQL este corriendo
)
echo ============================================================
echo.
pause
