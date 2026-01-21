@echo off
echo ============================================================
echo   VER LINEA 89 DEL FXML COMPILADO
echo ============================================================
echo.

echo Mostrando lineas 85-95 del archivo compilado:
echo.
powershell -Command "Get-Content C:\BARVIP\target\classes\fxml\ventas.fxml | Select-Object -Skip 84 -First 11 | ForEach-Object -Begin { $i = 85 } -Process { Write-Host \"$i : $_\"; $i++ }"

echo.
echo ============================================================
pause
