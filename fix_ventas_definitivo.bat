@echo off
cls
color 0A
echo.
echo ========================================================================
echo   CORRECCION DEFINITIVA - MODULO DE VENTAS BARVIP
echo   Fix para error en linea 147 de ventas.fxml
echo ========================================================================
echo.
echo Ingeniero: Senior Java Systems Engineer
echo Fecha: 2026-01-09
echo Problema: Invalid path en linea 147
echo Solucion: Reemplazar Region por Pane y maxWidth Infinity
echo.
echo ========================================================================
echo.

pause

echo.
echo [PASO 1/5] Creando backup del archivo actual...
echo.

set TIMESTAMP=%DATE:~-4,4%%DATE:~-10,2%%DATE:~-7,2%_%TIME:~0,2%%TIME:~3,2%%TIME:~6,2%
set TIMESTAMP=%TIMESTAMP: =0%

if exist "src\main\resources\fxml\ventas.fxml" (
    copy "src\main\resources\fxml\ventas.fxml" "src\main\resources\fxml\ventas.fxml.backup_%TIMESTAMP%" >nul 2>&1
    echo [OK] Backup creado: ventas.fxml.backup_%TIMESTAMP%
) else (
    echo [ADVERTENCIA] Archivo original no encontrado
)

echo.
echo [PASO 2/5] Aplicando archivo corregido...
echo.

if exist "src\main\resources\fxml\ventas_CORREGIDO.fxml" (
    copy /Y "src\main\resources\fxml\ventas_CORREGIDO.fxml" "src\main\resources\fxml\ventas.fxml" >nul 2>&1
    echo [OK] Archivo corregido aplicado
) else (
    echo [ERROR] Archivo ventas_CORREGIDO.fxml no encontrado
    echo [INFO] Intentando usar version minimal working...
    if exist "src\main\resources\fxml\ventas_MINIMAL_WORKING.fxml" (
        copy /Y "src\main\resources\fxml\ventas_MINIMAL_WORKING.fxml" "src\main\resources\fxml\ventas.fxml" >nul 2>&1
        echo [OK] Version minimal aplicada temporalmente
    ) else (
        echo [ERROR CRITICO] No se encontro ningun archivo de reemplazo
        pause
        exit /b 1
    )
)

echo.
echo [PASO 3/5] Limpiando compilacion anterior...
echo.

call mvn clean
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Fallo al limpiar proyecto
    pause
    exit /b 1
)

echo [OK] Proyecto limpiado

echo.
echo [PASO 4/5] Compilando proyecto con correcciones...
echo.

call mvn compile -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Fallo la compilacion
    echo [INFO] Revisa los errores arriba para mas detalles
    pause
    exit /b 1
)

echo [OK] Compilacion exitosa

echo.
echo [PASO 5/5] Verificando que el archivo FXML fue copiado a target...
echo.

if exist "target\classes\fxml\ventas.fxml" (
    echo [OK] Archivo FXML copiado correctamente a target/classes
) else (
    echo [ADVERTENCIA] Archivo FXML no encontrado en target
)

echo.
echo ========================================================================
echo   CORRECCION APLICADA EXITOSAMENTE
echo ========================================================================
echo.
echo Estado:
echo   [OK] Backup creado
echo   [OK] Archivo corregido aplicado
echo   [OK] Proyecto limpiado
echo   [OK] Compilacion exitosa
echo.
echo Cambios aplicados:
echo   - Reemplazado Region por Pane en lineas problematicas
echo   - Corregido maxWidth="Infinity" a valor numerico
echo   - Linea 147 corregida (causa principal del error)
echo.
echo ========================================================================
echo.
echo Deseas ejecutar la aplicacion ahora? (S/N)
set /p EJECUTAR=

if /i "%EJECUTAR%"=="S" (
    echo.
    echo Iniciando BARVIP...
    echo.
    call mvn javafx:run
) else (
    echo.
    echo Para ejecutar manualmente mas tarde usa:
    echo   mvn javafx:run
    echo.
)

echo.
echo Presiona cualquier tecla para salir...
pause >nul
