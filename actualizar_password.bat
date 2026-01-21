@echo off
echo ============================================================
echo   ACTUALIZAR CONTRASENA DE ADMIN - BARVIP
echo ============================================================
echo.
echo Compilando proyecto...
call mvn compile

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: No se pudo compilar el proyecto
    pause
    exit /b 1
)

echo.
echo Ejecutando SetupUsuarios...
echo.
echo INSTRUCCIONES:
echo 1. Ingresa la nueva contrasena cuando se te solicite
echo 2. Confirma la contrasena
echo 3. Espera la verificacion exitosa
echo.
pause

java -cp "target/classes;%USERPROFILE%\.m2\repository\org\postgresql\postgresql\42.6.0\postgresql-42.6.0.jar;%USERPROFILE%\.m2\repository\com\zaxxer\HikariCP\5.0.1\HikariCP-5.0.1.jar;%USERPROFILE%\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar;%USERPROFILE%\.m2\repository\org\slf4j\slf4j-api\2.0.7\slf4j-api-2.0.7.jar;%USERPROFILE%\.m2\repository\ch\qos\logback\logback-classic\1.4.8\logback-classic-1.4.8.jar;%USERPROFILE%\.m2\repository\ch\qos\logback\logback-core\1.4.8\logback-core-1.4.8.jar" com.barvip.util.SetupUsuarios

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo.
    echo PROCESO COMPLETADO
    echo.
    echo Ahora cierra la aplicacion BARVIP si esta corriendo
    echo y vuelve a iniciarla para probar el login.
) else (
    echo ERROR: Algo salio mal
)
echo ============================================================
echo.
pause
