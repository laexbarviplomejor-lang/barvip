@echo off
echo ============================================================
echo   REPARAR ARCHIVO VENTAS.FXML
echo ============================================================
echo.

echo Haciendo backup del archivo actual...
copy /Y "C:\BARVIP\src\main\resources\fxml\ventas.fxml" "C:\BARVIP\src\main\resources\fxml\ventas.fxml.old"

echo.
echo Reemplazando con version reparada...
copy /Y "C:\BARVIP\src\main\resources\fxml\ventas_FIXED.fxml" "C:\BARVIP\src\main\resources\fxml\ventas.fxml"

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Archivo ventas.fxml reparado
    echo.
    echo Ahora recompila y ejecuta la aplicacion:
    echo   mvn clean compile
    echo   mvn javafx:run
) else (
    echo ERROR: No se pudo reparar el archivo
)
echo ============================================================
echo.
pause
