@echo off
echo ============================================================
echo   VERIFICAR ARCHIVOS VENTAS.FXML
echo ============================================================
echo.

echo Archivo en src:
dir "C:\BARVIP\src\main\resources\fxml\ventas.fxml"
echo.

echo Archivo en target:
dir "C:\BARVIP\target\classes\fxml\ventas.fxml"
echo.

echo Primeras 20 lineas del archivo en target:
powershell -Command "Get-Content C:\BARVIP\target\classes\fxml\ventas.fxml -Head 20"

echo.
echo ============================================================
pause
