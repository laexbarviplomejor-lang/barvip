@echo off
echo ============================================================
echo   FORZAR SOLUCION MODULO VENTAS
echo ============================================================
echo.

echo Paso 1: Eliminando archivos compilados antiguos...
del /F /Q "C:\BARVIP\target\classes\fxml\ventas.fxml" 2>nul

echo.
echo Paso 2: Copiando FXML minimalista que funciona...
copy /Y "C:\BARVIP\src\main\resources\fxml\ventas_MINIMAL_WORKING.fxml" "C:\BARVIP\src\main\resources\fxml\ventas.fxml"

echo.
echo Paso 3: Recompilando FORZADO (clean)...
call mvn clean compile -DskipTests

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Recompilado exitosamente
    echo.
    echo Ahora ejecuta: mvn javafx:run
) else (
    echo ERROR en compilacion
)
echo ============================================================
echo.
pause
