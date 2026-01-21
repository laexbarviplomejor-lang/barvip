# ============================================================
# AUDITORÍA PROFESIONAL - SISTEMA DE GESTIÓN AGRÍCOLA
# Ingeniero Senior en Sistemas - Análisis de Arquitectura Java
# ============================================================

param(
    [Parameter(Mandatory=$false)]
    [string]$ProjectPath = (Get-Location).Path,
    
    [Parameter(Mandatory=$false)]
    [string]$OutputPath = "$env:USERPROFILE\Desktop\Auditoria_Agricola"
)

# Configuración de colores para consola
$host.UI.RawUI.ForegroundColor = "White"

# Función para mostrar encabezados
function Write-Header {
    param([string]$Title)
    Write-Host "`n" + ("=" * 80) -ForegroundColor Cyan
    Write-Host $Title -ForegroundColor Cyan
    Write-Host ("=" * 80) -ForegroundColor Cyan
}

# Función para análisis de código Java
function Analyze-JavaCode {
    param([string]$FilePath)
    
    $content = Get-Content -Path $FilePath -Raw -ErrorAction SilentlyContinue
    if (-not $content) { return $null }
    
    $analysis = @{
        FileName = Split-Path $FilePath -Leaf
        FilePath = $FilePath
        Lines = ($content -split "`r`n" | Measure-Object).Count
        Methods = @()
        Imports = @()
        Issues = @()
        Metrics = @{}
        Patterns = @()
    }
    
    # Detectar imports
    $importMatches = [regex]::Matches($content, "^import\s+(.+?);", [System.Text.RegularExpressions.RegexOptions]::Multiline)
    $analysis.Imports = $importMatches | ForEach-Object { $_.Groups[1].Value }
    
    # Detectar métodos y constructores
    $methodPattern = "(public|private|protected|static|\s) +[\w\<\>\[\]]+\s+(\w+) *\([^\)]*\) *(\{?|[^;])"
    $methodMatches = [regex]::Matches($content, $methodPattern, [System.Text.RegularExpressions.RegexOptions]::Multiline)
    
    foreach ($match in $methodMatches) {
        $methodName = $match.Groups[2].Value
        if ($methodName -ne "class" -and $methodName -ne "interface") {
            $analysis.Methods += $methodName
        }
    }
    
    # Detectar patrones arquitectónicos
    if ($analysis.Imports -match "javafx") {
        $analysis.Patterns += "JavaFX_UI"
    }
    
    if ($content -match "extends\s+Application") {
        $analysis.Patterns += "JavaFX_Application"
    }
    
    if ($content -match "@FXML") {
        $analysis.Patterns += "FXML_Controller"
    }
    
    if ($content -match "implements\s+Initializable") {
        $analysis.Patterns += "JavaFX_Initializable"
    }
    
    # Detectar conexiones a base de datos
    if ($content -match "Connection|PreparedStatement|ResultSet|DriverManager") {
        $analysis.Patterns += "Database_Access"
    }
    
    # Detectar posibles problemas
    if ($content -match "System\.out\.println") {
        $analysis.Issues += "System.out.println encontrado - usar logger profesional"
    }
    
    if ($content -match "catch\s*\(\s*Exception\s+") {
        $analysis.Issues += "Catch genérico de Exception"
    }
    
    if ($content -match "SELECT\s+\*") {
        $analysis.Issues += "SELECT * en queries SQL"
    }
    
    if ($content -match "Thread\.sleep\(") {
        $analysis.Issues += "Thread.sleep() en código de UI"
    }
    
    # Análisis de complejidad básica
    $analysis.Metrics.MethodCount = $analysis.Methods.Count
    $analysis.Metrics.ImportCount = $analysis.Imports.Count
    
    return $analysis
}

# Función para análisis de archivos FXML
function Analyze-FXML {
    param([string]$FilePath)
    
    $content = Get-Content -Path $FilePath -Raw -ErrorAction SilentlyContinue
    if (-not $content) { return $null }
    
    $analysis = @{
        FileName = Split-Path $FilePath -Leaf
        Controller = ""
        UI_Components = @{}
        Event_Handlers = @()
    }
    
    # Extraer controlador
    $controllerMatch = [regex]::Match($content, 'fx:controller="(.+?)"')
    if ($controllerMatch.Success) {
        $analysis.Controller = $controllerMatch.Groups[1].Value
    }
    
    # Contar componentes UI
    $components = @{
        Button = [regex]::Matches($content, '<Button', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        Label = [regex]::Matches($content, '<Label', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        TextField = [regex]::Matches($content, '<TextField', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        TableView = [regex]::Matches($content, '<TableView', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        ComboBox = [regex]::Matches($content, '<ComboBox', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        Menu = [regex]::Matches($content, '<Menu', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
        Chart = [regex]::Matches($content, '<.*Chart', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    }
    
    $analysis.UI_Components = $components
    
    # Detectar manejadores de eventos
    $eventMatches = [regex]::Matches($content, 'onAction="#(.+?)"')
    foreach ($match in $eventMatches) {
        $analysis.Event_Handlers += $match.Groups[1].Value
    }
    
    return $analysis
}

# Función para análisis de SQL
function Analyze-SQL {
    param([string]$FilePath)
    
    $content = Get-Content -Path $FilePath -Raw -ErrorAction SilentlyContinue
    if (-not $content) { return $null }
    
    $analysis = @{
        FileName = Split-Path $FilePath -Leaf
        Statements = @{
            CREATE = 0
            SELECT = 0
            INSERT = 0
            UPDATE = 0
            DELETE = 0
            ALTER = 0
            DROP = 0
        }
        Tables = @()
        Issues = @()
    }
    
    # Análisis de sentencias SQL
    $analysis.Statements.CREATE = [regex]::Matches($content, 'CREATE\s+(TABLE|VIEW|INDEX)', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    $analysis.Statements.SELECT = [regex]::Matches($content, 'SELECT\s+.+?\s+FROM', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    $analysis.Statements.INSERT = [regex]::Matches($content, 'INSERT\s+INTO', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    $analysis.Statements.UPDATE = [regex]::Matches($content, 'UPDATE\s+.+?\s+SET', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    $analysis.Statements.DELETE = [regex]::Matches($content, 'DELETE\s+FROM', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase).Count
    
    # Extraer nombres de tablas
    $tableMatches = [regex]::Matches($content, 'CREATE\s+TABLE\s+(\w+)', [System.Text.RegularExpressions.RegexOptions]::IgnoreCase)
    foreach ($match in $tableMatches) {
        $analysis.Tables += $match.Groups[1].Value
    }
    
    # Detectar problemas
    if ($content -match 'SELECT\s+\*') {
        $analysis.Issues += "Uso de SELECT * - especificar columnas explícitamente"
    }
    
    if ($content -match 'DROP\s+TABLE') {
        $analysis.Issues += "Sentencias DROP TABLE presentes - revisar scripts de producción"
    }
    
    return $analysis
}

# Función para generar informe HTML
function Generate-HTMLReport {
    param(
        [hashtable]$ProjectAnalysis,
        [string]$OutputPath
    )
    
    $htmlContent = @'
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Auditoría Sistema de Gestión Agrícola</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }
        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 20px rgba(0,0,0,0.1); }
        h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }
        h2 { color: #34495e; margin-top: 30px; }
        h3 { color: #7f8c8d; }
        .section { background: #f8f9fa; padding: 15px; margin: 20px 0; border-left: 4px solid #3498db; }
        .metric { display: inline-block; background: #3498db; color: white; padding: 5px 15px; margin: 5px; border-radius: 20px; }
        .issue { background: #ffebee; padding: 10px; margin: 5px 0; border-left: 4px solid #f44336; }
        .warning { background: #fff3e0; padding: 10px; margin: 5px 0; border-left: 4px solid #ff9800; }
        .success { background: #e8f5e9; padding: 10px; margin: 5px 0; border-left: 4px solid #4caf50; }
        table { width: 100%; border-collapse: collapse; margin: 20px 0; }
        th { background: #34495e; color: white; padding: 10px; text-align: left; }
        td { padding: 10px; border-bottom: 1px solid #ddd; }
        tr:hover { background: #f5f5f5; }
        .pattern { background: #e3f2fd; padding: 3px 8px; margin: 2px; border-radius: 3px; display: inline-block; }
        .timestamp { color: #7f8c8d; font-size: 0.9em; float: right; }
    </style>
</head>
<body>
    <div class="container">
        <h1>Auditoría de Sistema de Gestión Agrícola <span class="timestamp">' + (Get-Date -Format 'dd/MM/yyyy HH:mm') + '</span></h1>
        
        <div class="section">
            <h2>📊 Resumen del Proyecto</h2>
            <p><strong>Directorio analizado:</strong> ' + $ProjectAnalysis.ProjectPath + '</p>
            <p><strong>Total archivos:</strong> ' + $ProjectAnalysis.FileCount + '</p>
            <p><strong>Tamaño total:</strong> ' + [math]::Round($ProjectAnalysis.TotalSizeMB, 2) + ' MB</p>
            <p><strong>Tiempo de análisis:</strong> ' + $ProjectAnalysis.AnalysisTime + ' segundos</p>
        </div>
        
        <div class="section">
            <h2>📁 Estructura de Archivos</h2>
            <table>
                <tr><th>Tipo</th><th>Cantidad</th><th>Porcentaje</th></tr>
'@
    
    foreach ($fileType in $ProjectAnalysis.FileTypes.Keys) {
        $count = $ProjectAnalysis.FileTypes[$fileType]
        $percentage = [math]::Round(($count / $ProjectAnalysis.FileCount) * 100, 2)
        $htmlContent += "<tr><td>$fileType</td><td>$count</td><td>$percentage%</td></tr>"
    }
    
    $htmlContent += @'
            </table>
        </div>
        
        <div class="section">
            <h2>☕ Análisis de Código Java</h2>
            <h3>Métricas Totales:</h3>
            <span class="metric">Archivos Java: ' + $ProjectAnalysis.JavaFiles.Count + '</span>
            <span class="metric">Líneas de código: ' + $ProjectAnalysis.JavaMetrics.TotalLines + '</span>
            <span class="metric">Métodos: ' + $ProjectAnalysis.JavaMetrics.TotalMethods + '</span>
            <span class="metric">Clases: ' + $ProjectAnalysis.JavaMetrics.ClassCount + '</span>
            
            <h3>Patrones Arquitectónicos Detectados:</h3>
'@
    
    foreach ($pattern in $ProjectAnalysis.JavaPatterns) {
        $htmlContent += "<span class='pattern'>$pattern</span>"
    }
    
    if ($ProjectAnalysis.JavaIssues.Count -gt 0) {
        $htmlContent += "<h3>⚠️ Problemas Detectados:</h3>"
        foreach ($issue in $ProjectAnalysis.JavaIssues) {
            $htmlContent += "<div class='issue'>$issue</div>"
        }
    }
    
    $htmlContent += @'
        </div>
        
        <div class="section">
            <h2>🎨 Análisis de Interfaces JavaFX</h2>
            <h3>Resumen FXML:</h3>
            <span class="metric">Archivos FXML: ' + $ProjectAnalysis.FXMLFiles.Count + '</span>
            <span class="metric">Controladores: ' + $ProjectAnalysis.FXMLMetrics.ControllerCount + '</span>
            
            <h3>Componentes UI Totales:</h3>
            <table>
                <tr>
'@
    
    foreach ($component in $ProjectAnalysis.FXMLMetrics.TotalComponents.Keys) {
        $count = $ProjectAnalysis.FXMLMetrics.TotalComponents[$component]
        $htmlContent += "<th>$component</th>"
    }
    
    $htmlContent += "</tr><tr>"
    
    foreach ($component in $ProjectAnalysis.FXMLMetrics.TotalComponents.Keys) {
        $count = $ProjectAnalysis.FXMLMetrics.TotalComponents[$component]
        $htmlContent += "<td>$count</td>"
    }
    
    $htmlContent += @'
                </tr>
            </table>
        </div>
        
        <div class="section">
            <h2>🗄️ Análisis de Base de Datos</h2>
            <h3>Archivos SQL:</h3>
            <span class="metric">Archivos SQL: ' + $ProjectAnalysis.SQLFiles.Count + '</span>
            <span class="metric">Tablas detectadas: ' + $ProjectAnalysis.SQLMetrics.TableCount + '</span>
            
            <h3>Sentencias SQL:</h3>
            <table>
                <tr>
'@
    
    foreach ($statement in $ProjectAnalysis.SQLMetrics.Statements.Keys) {
        $count = $ProjectAnalysis.SQLMetrics.Statements[$statement]
        $htmlContent += "<th>$statement</th>"
    }
    
    $htmlContent += "</tr><tr>"
    
    foreach ($statement in $ProjectAnalysis.SQLMetrics.Statements.Keys) {
        $count = $ProjectAnalysis.SQLMetrics.Statements[$statement]
        $htmlContent += "<td>$count</td>"
    }
    
    $htmlContent += @'
                </tr>
            </table>
            
            <h3>Tablas Identificadas:</h3>
            <div class="success">
'@
    
    foreach ($table in $ProjectAnalysis.SQLMetrics.Tables) {
        $htmlContent += "<span style='background:#c8e6c9; padding:3px 8px; margin:2px; border-radius:3px; display:inline-block;'>$table</span>"
    }
    
    $htmlContent += @'
            </div>
        </div>
        
        <div class="section">
            <h2>🚀 Recomendaciones Técnicas</h2>
            <div class="warning">
                <h3>Prioridad Alta:</h3>
'@
    
    $recommendations = @(
        "Implementar manejo centralizado de conexiones a base de datos",
        "Agregar logging profesional (Log4j2 o SLF4J)",
        "Separar lógica de negocio de controladores JavaFX",
        "Implementar manejo de transacciones",
        "Crear capa de persistencia independiente"
    )
    
    foreach ($rec in $recommendations) {
        $htmlContent += "<p>✅ $rec</p>"
    }
    
    $htmlContent += @'
            </div>
            
            <div class="success">
                <h3>Mejoras Arquitectónicas:</h3>
                <p>🔹 Implementar patrón Repository para acceso a datos</p>
                <p>🔹 Separar servicios de negocio en capa independiente</p>
                <p>🔹 Crear DTOs para transferencia de datos</p>
                <p>🔹 Implementar validación de datos en capa de negocio</p>
                <p>🔹 Considerar migración a Java 17+ (LTS)</p>
            </div>
        </div>
        
        <div class="section">
            <h2>📈 Próximos Pasos</h2>
            <ol>
                <li>Revisar y corregir los problemas detectados</li>
                <li>Implementar las recomendaciones de prioridad alta</li>
                <li>Crear pruebas unitarias para componentes críticos</li>
                <li>Documentar la arquitectura del sistema</li>
                <li>Establecer pipeline de CI/CD para despliegue</li>
            </ol>
        </div>
    </div>
</body>
</html>
'@
    
    $htmlContent | Out-File -FilePath "$OutputPath\auditoria_detallada.html" -Encoding UTF8
}

# ============================================================
# INICIO DE LA AUDITORÍA
# ============================================================

Clear-Host
Write-Header "AUDITORÍA DE SISTEMA DE GESTIÓN AGRÍCOLA - JAVA/JAVAFX"
Write-Host "Ingeniero Senior en Sistemas | $(Get-Date -Format 'dd/MM/yyyy HH:mm:ss')" -ForegroundColor Yellow
Write-Host "Directorio a analizar: $ProjectPath" -ForegroundColor Green

# Verificar directorio
if (-not (Test-Path $ProjectPath)) {
    Write-Host "ERROR: El directorio no existe." -ForegroundColor Red
    exit 1
}

# Crear directorio de salida
if (-not (Test-Path $OutputPath)) {
    New-Item -ItemType Directory -Path $OutputPath -Force | Out-Null
}

$startTime = Get-Date
$reportFile = "$OutputPath\auditoria_completa.txt"

# Iniciar auditoría
Write-Header "FASE 1: ESCANEO DE ESTRUCTURA DEL PROYECTO"

# Obtener todos los archivos
$allFiles = Get-ChildItem -Path $ProjectPath -Recurse -File | 
    Where-Object { $_.FullName -notmatch '\\\.git\\' } |
    Select-Object FullName, Length, Extension, LastWriteTime

$fileTypes = @{}
$javaFiles = @()
$fxmlFiles = @()
$sqlFiles = @()
$configFiles = @()
$resourceFiles = @()
$totalSizeBytes = 0

foreach ($file in $allFiles) {
    $ext = $file.Extension.ToLower()
    $totalSizeBytes += $file.Length
    
    if ($fileTypes.ContainsKey($ext)) {
        $fileTypes[$ext]++
    } else {
        $fileTypes[$ext] = 1
    }
    
    # Clasificar archivos
    switch ($ext) {
        '.java' { $javaFiles += $file.FullName }
        '.fxml' { $fxmlFiles += $file.FullName }
        {$_ -in '.sql', '.psql'} { $sqlFiles += $file.FullName }
        {$_ -in '.xml', '.properties', '.config', '.yml', '.yaml'} { $configFiles += $file.FullName }
        {$_ -in '.css', '.png', '.jpg', '.jpeg', '.gif', '.bmp'} { $resourceFiles += $file.FullName }
        default { 
            if ($ext -ne '') { 
                if (-not $fileTypes.ContainsKey('otros')) {
                    $fileTypes['otros'] = 0
                }
                $fileTypes['otros']++ 
            }
        }
    }
}

Write-Host "✓ Archivos encontrados: $($allFiles.Count)" -ForegroundColor Green
Write-Host "✓ Tamaño total: $([math]::Round($totalSizeBytes/1MB, 2)) MB" -ForegroundColor Green

Write-Header "FASE 2: ANÁLISIS DE CÓDIGO JAVA"
$javaAnalysis = @()
$javaPatterns = @{}
$javaIssues = @()
$totalJavaLines = 0
$totalJavaMethods = 0

foreach ($javaFile in $javaFiles) {
    Write-Host "  Analizando: $(Split-Path $javaFile -Leaf)" -ForegroundColor Gray
    $analysis = Analyze-JavaCode -FilePath $javaFile
    
    if ($analysis) {
        $javaAnalysis += $analysis
        $totalJavaLines += $analysis.Lines
        $totalJavaMethods += $analysis.Methods.Count
        
        foreach ($pattern in $analysis.Patterns) {
            if ($javaPatterns.ContainsKey($pattern)) {
                $javaPatterns[$pattern]++
            } else {
                $javaPatterns[$pattern] = 1
            }
        }
        
        foreach ($issue in $analysis.Issues) {
            $javaIssues += "$(Split-Path $javaFile -Leaf): $issue"
        }
    }
}

Write-Host "✓ Archivos Java analizados: $($javaFiles.Count)" -ForegroundColor Green
Write-Host "✓ Líneas totales: $totalJavaLines" -ForegroundColor Green
Write-Host "✓ Métodos totales: $totalJavaMethods" -ForegroundColor Green

Write-Header "FASE 3: ANÁLISIS DE INTERFACES JAVAFX (FXML)"
$fxmlAnalysis = @()
$totalComponents = @{
    Button = 0
    Label = 0
    TextField = 0
    TableView = 0
    ComboBox = 0
    Menu = 0
    Chart = 0
}
$controllerCount = 0

foreach ($fxmlFile in $fxmlFiles) {
    Write-Host "  Analizando: $(Split-Path $fxmlFile -Leaf)" -ForegroundColor Gray
    $analysis = Analyze-FXML -FilePath $fxmlFile
    
    if ($analysis) {
        $fxmlAnalysis += $analysis
        
        if ($analysis.Controller) {
            $controllerCount++
        }
        
        foreach ($component in $analysis.UI_Components.Keys) {
            $totalComponents[$component] += $analysis.UI_Components[$component]
        }
    }
}

Write-Host "✓ Archivos FXML analizados: $($fxmlFiles.Count)" -ForegroundColor Green
Write-Host "✓ Controladores encontrados: $controllerCount" -ForegroundColor Green

Write-Header "FASE 4: ANÁLISIS DE BASE DE DATOS (SQL)"
$sqlAnalysis = @()
$totalStatements = @{
    CREATE = 0
    SELECT = 0
    INSERT = 0
    UPDATE = 0
    DELETE = 0
    ALTER = 0
    DROP = 0
}
$allTables = @()

foreach ($sqlFile in $sqlFiles) {
    Write-Host "  Analizando: $(Split-Path $sqlFile -Leaf)" -ForegroundColor Gray
    $analysis = Analyze-SQL -FilePath $sqlFile
    
    if ($analysis) {
        $sqlAnalysis += $analysis
        
        foreach ($statement in $analysis.Statements.Keys) {
            $totalStatements[$statement] += $analysis.Statements[$statement]
        }
        
        $allTables += $analysis.Tables
    }
}

Write-Host "✓ Archivos SQL analizados: $($sqlFiles.Count)" -ForegroundColor Green
Write-Host "✓ Tablas identificadas: $($allTables.Count)" -ForegroundColor Green

Write-Header "FASE 5: GENERACIÓN DE REPORTES"

# Compilar resultados
$projectAnalysis = @{
    ProjectPath = $ProjectPath
    FileCount = $allFiles.Count
    TotalSizeMB = [math]::Round($totalSizeBytes/1MB, 2)
    AnalysisTime = [math]::Round(((Get-Date) - $startTime).TotalSeconds, 2)
    FileTypes = $fileTypes
    JavaFiles = $javaFiles
    FXMLFiles = $fxmlFiles
    SQLFiles = $sqlFiles
    ConfigFiles = $configFiles
    ResourceFiles = $resourceFiles
    JavaMetrics = @{
        TotalLines = $totalJavaLines
        TotalMethods = $totalJavaMethods
        ClassCount = ($javaFiles | Where-Object { $_ -match "\.java$" -and (Get-Content $_ -Raw) -match "class\s+\w+" }).Count
    }
    JavaPatterns = $javaPatterns.Keys
    JavaIssues = $javaIssues | Select-Object -Unique
    FXMLMetrics = @{
        ControllerCount = $controllerCount
        TotalComponents = $totalComponents
    }
    SQLMetrics = @{
        TableCount = $allTables.Count
        Statements = $totalStatements
        Tables = $allTables | Select-Object -Unique
    }
}

# Generar reporte detallado
$reportContent = @"
============================================================
AUDITORÍA PROFESIONAL - SISTEMA DE GESTIÓN AGRÍCOLA
Fecha: $(Get-Date -Format 'dd/MM/yyyy HH:mm:ss')
Ingeniero Senior en Sistemas - Especialista Java/JavAFX
============================================================

RESUMEN DEL PROYECTO
--------------------
Directorio: $ProjectPath
Total archivos: $($allFiles.Count)
Tamaño total: $([math]::Round($totalSizeBytes/1MB, 2)) MB
Tiempo de análisis: $($projectAnalysis.AnalysisTime) segundos

ESTRUCTURA DE ARCHIVOS
----------------------
"@

foreach ($type in ($fileTypes.Keys | Sort-Object)) {
    $count = $fileTypes[$type]
    $percentage = [math]::Round(($count / $allFiles.Count) * 100, 2)
    $reportContent += "$type : $count archivos ($percentage%)`n"
}

$reportContent += @"

ANÁLISIS DE CÓDIGO JAVA
-----------------------
Archivos Java: $($javaFiles.Count)
Líneas de código: $totalJavaLines
Métodos: $totalJavaMethods

Patrones arquitectónicos detectados:
"@

foreach ($pattern in ($javaPatterns.Keys | Sort-Object)) {
    $count = $javaPatterns[$pattern]
    $reportContent += "- $pattern ($count archivos)`n"
}

if ($javaIssues.Count -gt 0) {
    $reportContent += "`nPROBLEMAS DETECTADOS EN JAVA:`n"
    foreach ($issue in ($javaIssues | Select-Object -Unique)) {
        $reportContent += "⚠ $issue`n"
    }
}

$reportContent += @"

ANÁLISIS DE INTERFAZ JAVAFX
---------------------------
Archivos FXML: $($fxmlFiles.Count)
Controladores: $controllerCount

Componentes UI totales:
- Botones: $($totalComponents.Button)
- Labels: $($totalComponents.Label)
- Campos de texto: $($totalComponents.TextField)
- Tablas: $($totalComponents.TableView)
- Combobox: $($totalComponents.ComboBox)
- Menús: $($totalComponents.Menu)
- Gráficos: $($totalComponents.Chart)

ANÁLISIS DE BASE DE DATOS
-------------------------
Archivos SQL: $($sqlFiles.Count)
Tablas identificadas: $($allTables.Count)

Sentencias SQL:
- CREATE: $($totalStatements.CREATE)
- SELECT: $($totalStatements.SELECT)
- INSERT: $($totalStatements.INSERT)
- UPDATE: $($totalStatements.UPDATE)
- DELETE: $($totalStatements.DELETE)

Tablas:
"@

foreach ($table in ($allTables | Select-Object -Unique)) {
    $reportContent += "- $table`n"
}

$reportContent += @"

RECOMENDACIONES TÉCNICAS PRIORITARIAS
-------------------------------------
1. IMPLEMENTAR MANEJO DE CONEXIONES:
   - Usar Connection Pool (HikariCP)
   - Centralizar configuración de base de datos
   - Implementar patrón Repository

2. MEJORAR ARQUITECTURA:
   - Separar lógica de negocio de controladores
   - Crear capa de servicios independiente
   - Implementar DTOs para transferencia de datos

3. SEGURIDAD Y ROBUSTEZ:
   - Usar PreparedStatement para evitar SQL injection
   - Implementar transacciones para operaciones críticas
   - Agregar logging profesional (Log4j2)

4. OPTIMIZACIÓN JAVAFX:
   - Usar Task para operaciones largas
   - Implementar binding de propiedades correctamente
   - Separar estilos en archivos CSS externos

5. BASE DE DATOS:
   - Revisar índices para tablas grandes
   - Implementar backups automáticos
   - Considerar migración a PostgreSQL 14+

PRÓXIMOS PASOS
--------------
1. Revisar y corregir problemas detectados
2. Implementar las 3 recomendaciones de mayor prioridad
3. Crear pruebas unitarias básicas
4. Documentar arquitectura actual
5. Planificar migración a Java 17 (LTS)

============================================================
AUDITORÍA COMPLETADA - $(Get-Date -Format 'dd/MM/yyyy HH:mm:ss')
============================================================
"@

# Guardar reporte
$reportContent | Out-File -FilePath $reportFile -Encoding UTF8

# Generar reporte HTML
Write-Host "Generando reporte HTML detallado..." -ForegroundColor Cyan
Generate-HTMLReport -ProjectAnalysis $projectAnalysis -OutputPath $OutputPath

$endTime = Get-Date
$totalTime = [math]::Round(($endTime - $startTime).TotalSeconds, 2)

Write-Header "AUDITORÍA COMPLETADA"
Write-Host "✅ Reporte generado exitosamente!" -ForegroundColor Green
Write-Host ""
Write-Host "📄 Reporte detallado: $reportFile" -ForegroundColor Yellow
Write-Host "🌐 Reporte HTML: $OutputPath\auditoria_detallada.html" -ForegroundColor Yellow
Write-Host ""
Write-Host "⏱️  Tiempo total de análisis: $totalTime segundos" -ForegroundColor Cyan
Write-Host ""
Write-Host "📋 RESUMEN FINAL:" -ForegroundColor White
Write-Host "   • Archivos totales: $($allFiles.Count)" -ForegroundColor White
Write-Host "   • Código Java: $($javaFiles.Count) archivos, $totalJavaLines líneas" -ForegroundColor White
Write-Host "   • Interfaces FXML: $($fxmlFiles.Count) archivos" -ForegroundColor White
Write-Host "   • SQL: $($sqlFiles.Count) archivos, $($allTables.Count) tablas" -ForegroundColor White
Write-Host ""
Write-Host "🚀 Ejecuta el siguiente comando para ver el reporte HTML:" -ForegroundColor Magenta
Write-Host "Start-Process `"$OutputPath\auditoria_detallada.html`"" -ForegroundColor Magenta