$lines = Get-Content "C:\BARVIP\src\main\resources\fxml\ventas.fxml"
Write-Host "Total de lineas: $($lines.Count)"
Write-Host ""
Write-Host "Lineas 145-150:"
for ($i = 144; $i -lt 150; $i++) {
    if ($i -lt $lines.Count) {
        Write-Host ("{0,3}: {1}" -f ($i+1), $lines[$i])
    }
}
