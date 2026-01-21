@echo off
echo ============================================================
echo   RESETEAR CONTRASENA DE ADMIN - BARVIP
echo ============================================================
echo.
echo Este script restablecera la contrasena del usuario admin
echo.
echo Credenciales despues del reset:
echo   Usuario: admin
echo   Contrasena: Admin!123
echo.
echo Requisitos cumplidos:
echo   - 9 caracteres
echo   - Contiene letras
echo   - Contiene numeros
echo   - Contiene caracteres especiales
echo.
pause

echo.
echo Ejecutando script SQL...
echo.

psql -U postgres -d barvip -f resetear_admin_final.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Contrasena restablecida correctamente
    echo.
    echo Ya puedes iniciar sesion con:
    echo   Usuario: admin
    echo   Contrasena: Admin!123
    echo.
    echo IMPORTANTE: Recuerda que la contrasena incluye el signo !
) else (
    echo ERROR: No se pudo restablecer la contrasena
    echo Verifica que PostgreSQL este corriendo
)
echo ============================================================
echo.
pause
