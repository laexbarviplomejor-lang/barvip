# Verificador PowerShell de FXML
Write-Host "=== VERIFICADOR FXML - BAR VIP ===" -ForegroundColor Cyan

$fxmlPath = "C:\BARVIP\src\main\resources\fxml\ventas.fxml"
if (!(Test-Path $fxmlPath)) {
    Write-Host "? Archivo no encontrado: $fxmlPath" -ForegroundColor Red
    exit 1
}

# Leer como bytes
$bytes = [System.IO.File]::ReadAllBytes($fxmlPath)
Write-Host "Tama?o: $($bytes.Length) bytes" -ForegroundColor White

# Verificar BOM
if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
    Write-Host "? CONTIENE BOM (EF BB BF)" -ForegroundColor Red
} else {
    Write-Host "? Sin BOM" -ForegroundColor Green
}

# Verificar que empiece con <?xml
$firstBytes = $bytes[0..10]
$firstText = [System.Text.Encoding]::UTF8.GetString($firstBytes)
if ($firstText.StartsWith("<?xml")) {
    Write-Host "? Empieza correctamente con '<?xml'" -ForegroundColor Green
} else {
    Write-Host "? NO empieza con '<?xml'" -ForegroundColor Red
    Write-Host "   Inicia con: $firstText" -ForegroundColor Yellow
}

# Mostrar contenido
Write-Host "`n=== CONTENIDO COMPLETO ===" -ForegroundColor Cyan
try {
    $content = Get-Content $fxmlPath -Encoding UTF8 -Raw
    Write-Host $content -ForegroundColor White
} catch {
    Write-Host "? Error leyendo como UTF-8: $_" -ForegroundColor Red
}

Write-Host "`n=== COMPROBACION FINAL ===" -ForegroundColor Cyan
Write-Host "1. Ejecuta: test_ventas.bat" -ForegroundColor Yellow
Write-Host "2. Si falla, revisa: CheckEncoding.cs" -ForegroundColor Yellow
Write-Host "3. Archivo fuente en: src/main/resources/fxml/ventas.fxml" -ForegroundColor Yellow
