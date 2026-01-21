@echo off
setlocal enabledelayedexpansion

set "file=C:\BARVIP\src\main\resources\fxml\ventas.fxml"
set "linenum=147"

powershell -Command "& {$lines = Get-Content '%file%'; Write-Host "Linea %linenum%: $($lines[%linenum%-1])"; Write-Host ''; Write-Host 'CONTEXT (lineas 145-150):'; for($i=144; $i -lt 150 -and $i -lt $lines.Count; $i++){Write-Host \"{0,3}: {1}\" -f ($i+1), $lines[$i]}}"

pause
