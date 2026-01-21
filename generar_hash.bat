@echo off
echo ============================================================
echo   GENERAR HASH BCRYPT CORRECTO
echo ============================================================
echo.
echo Compilando programa...
javac -cp "target\classes;%USERPROFILE%\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar" GenerarHashPassword.java

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: No se pudo compilar el programa
    echo Intentando con Maven classpath...
    
    echo.
    echo Usando Maven para ejecutar...
    mvn exec:java -Dexec.mainClass="GenerarHashPassword" -Dexec.classpathScope=compile
) else (
    echo.
    echo Ejecutando programa...
    java -cp ".;target\classes;%USERPROFILE%\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar" GenerarHashPassword
)

echo.
echo ============================================================
echo   COPIA EL COMANDO SQL Y EJECUTALO EN POSTGRESQL
echo ============================================================
echo.
pause
