@echo off
echo ============================================================
echo   ACTUALIZAR CONTRASENA DE ADMIN - BARVIP
echo ============================================================
echo.
echo Este programa te permitira establecer una nueva contrasena
echo para el usuario admin de forma segura.
echo.
echo IMPORTANTE: La contrasena debe tener al menos 6 caracteres
echo.
pause

echo.
echo Ejecutando SetupUsuarios...
echo.

mvn exec:java -Dexec.mainClass="com.barvip.util.SetupUsuarios" -Dexec.cleanupDaemonThreads=false

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo PROCESO COMPLETADO
    echo.
    echo Si la verificacion fue exitosa, cierra la aplicacion
    echo y vuelve a iniciarla para probar el login.
) else (
    echo ERROR: Algo salio mal
)
echo ============================================================
echo.
pause
