@echo off
echo Buscando bindings en ventas.fxml...
findstr /n /i "${" "C:\BARVIP\src\main\resources\fxml\ventas.fxml"
echo.
echo Buscando referencias a properties...
findstr /n "#" "C:\BARVIP\src\main\resources\fxml\ventas.fxml" | findstr /v "<!--"
pause
