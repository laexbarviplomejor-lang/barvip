@echo off
echo Revisando linea 147 de ventas.fxml...
powershell -Command "Get-Content 'C:\BARVIP\src\main\resources\fxml\ventas.fxml' | Select-Object -Skip 145 -First 5 | ForEach-Object -Begin {$i=146} -Process {Write-Host \"$i : $_\"; $i++}"
pause
