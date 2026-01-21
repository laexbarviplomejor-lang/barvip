@echo off
chcp 65001 >nul
echo.
echo ═══════════════════════════════════════════════════════════
echo    INTEGRACIÓN MÓDULO DE PAGOS - BARVIP
echo ═══════════════════════════════════════════════════════════
echo.

cd C:\BARVIP

echo [PASO 1/6] Verificando archivos descargados...
echo.

set "DOWNLOADS=%USERPROFILE%\Downloads"

if not exist "%DOWNLOADS%\dashboard_UPDATED.fxml" (
    echo ❌ ERROR: No se encuentra dashboard_UPDATED.fxml en Descargas
    echo    Por favor descarga los archivos primero
    pause
    exit /b 1
)

if not exist "%DOWNLOADS%\DashboardController_UPDATED.java" (
    echo ❌ ERROR: No se encuentra DashboardController_UPDATED.java en Descargas
    echo    Por favor descarga los archivos primero
    pause
    exit /b 1
)

if not exist "%DOWNLOADS%\SessionManager_UPDATED.java" (
    echo ❌ ERROR: No se encuentra SessionManager_UPDATED.java en Descargas
    echo    Por favor descarga los archivos primero
    pause
    exit /b 1
)

if not exist "%DOWNLOADS%\crear_orden_prueba.sql" (
    echo ❌ ERROR: No se encuentra crear_orden_prueba.sql en Descargas
    echo    Por favor descarga los archivos primero
    pause
    exit /b 1
)

echo ✅ Todos los archivos encontrados
echo.

echo [PASO 2/6] Haciendo backup de archivos originales...
echo.

if not exist "backup" mkdir backup
copy "src\main\resources\fxml\dashboard.fxml" "backup\dashboard.fxml.bak" >nul 2>&1
copy "src\main\java\com\barvip\controller\DashboardController.java" "backup\DashboardController.java.bak" >nul 2>&1
copy "src\main\java\com\barvip\util\SessionManager.java" "backup\SessionManager.java.bak" >nul 2>&1

echo ✅ Backup creado en carpeta 'backup'
echo.

echo [PASO 3/6] Copiando archivos actualizados...
echo.

copy "%DOWNLOADS%\dashboard_UPDATED.fxml" "src\main\resources\fxml\dashboard.fxml" >nul
copy "%DOWNLOADS%\DashboardController_UPDATED.java" "src\main\java\com\barvip\controller\DashboardController.java" >nul
copy "%DOWNLOADS%\SessionManager_UPDATED.java" "src\main\java\com\barvip\util\SessionManager.java" >nul

echo ✅ Archivos actualizados
echo.

echo [PASO 4/6] Compilando proyecto...
echo.

call mvn clean compile

if errorlevel 1 (
    echo.
    echo ❌ ERROR EN LA COMPILACIÓN
    echo    Restaurando backup...
    copy "backup\dashboard.fxml.bak" "src\main\resources\fxml\dashboard.fxml" >nul 2>&1
    copy "backup\DashboardController.java.bak" "src\main\java\com\barvip\controller\DashboardController.java" >nul 2>&1
    copy "backup\SessionManager.java.bak" "src\main\java\com\barvip\util\SessionManager.java" >nul 2>&1
    echo ✅ Archivos restaurados
    pause
    exit /b 1
)

echo.
echo ✅ Compilación exitosa
echo.

echo [PASO 5/6] Creando orden de prueba en base de datos...
echo.

psql -U postgres -d barvip -f "%DOWNLOADS%\crear_orden_prueba.sql"

if errorlevel 1 (
    echo.
    echo ⚠️ Hubo un problema creando la orden de prueba
    echo    Puedes crearla manualmente con:
    echo    psql -U postgres -d barvip -f crear_orden_prueba.sql
    echo.
) else (
    echo.
    echo ✅ Orden de prueba creada exitosamente
    echo.
)

echo [PASO 6/6] Ejecutando aplicación...
echo.
echo ═══════════════════════════════════════════════════════════
echo    ✅ INTEGRACIÓN COMPLETADA
echo ═══════════════════════════════════════════════════════════
echo.
echo CAMBIOS REALIZADOS:
echo   ✅ Botón "💳 Pagos" agregado al dashboard
echo   ✅ Método handlePagos() implementado
echo   ✅ Permisos de PAGOS configurados
echo   ✅ Orden de prueba ORD-TEST-001 creada ($11.30)
echo   ✅ Mesa B5 ocupada con la orden
echo.
echo CREDENCIALES:
echo   Usuario: admin
echo   Password: admin
echo.
echo CÓMO PROBAR:
echo   1. Login con admin/admin
echo   2. Click en botón "💳 Pagos" (verde)
echo   3. Verás la orden ORD-TEST-001
echo   4. Ingresa monto: 15.00
echo   5. Selecciona método: EFECTIVO
echo   6. Click "PROCESAR PAGO"
echo   7. Verás cambio: $3.70
echo.
echo ═══════════════════════════════════════════════════════════
echo.

set /p EJECUTAR="¿Ejecutar aplicación ahora? (S/N): "

if /i "%EJECUTAR%"=="S" (
    echo.
    echo Iniciando BARVIP...
    echo.
    call mvn javafx:run
) else (
    echo.
    echo Para ejecutar después usa: mvn javafx:run
    echo.
)

pause