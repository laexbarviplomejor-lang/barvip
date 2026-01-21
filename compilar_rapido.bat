@echo off
chcp 65001 > nul
cls
echo ================================================
echo ⚙️ COMPILACIÓN RÁPIDA
echo Sistema BARVIP - Módulo de Ventas
echo ================================================
echo.

echo 🔧 Compilando proyecto...
echo.

call mvn clean compile -q

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ COMPILACIÓN EXITOSA
    echo.
    echo El proyecto ha sido compilado correctamente.
    echo Puedes ejecutarlo con:
    echo    mvn javafx:run
    echo.
    echo O usar:
    echo    INICIAR_SISTEMA_COMPLETO.bat
    echo.
) else (
    echo.
    echo ❌ ERROR EN LA COMPILACIÓN
    echo.
    echo Revisa los mensajes de error anteriores.
    echo.
    echo Soluciones comunes:
    echo   - Verifica que no haya errores de sintaxis
    echo   - Asegúrate de que todos los imports estén correctos
    echo   - Ejecuta: mvn clean
    echo.
)

pause
