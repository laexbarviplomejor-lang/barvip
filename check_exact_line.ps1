$content = Get-Content "C:\BARVIP\target\classes\fxml\ventas.fxml"
$lines = $content[145..150]
for ($i = 0; $i -lt $lines.Count; $i++) {
    $lineNum = 146 + $i
    Write-Host "$lineNum : $($lines[$i])"
}
