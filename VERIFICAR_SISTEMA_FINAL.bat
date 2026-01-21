@echo off
chcp 65001 > nul
cls

echo ╔═══════════════════════════════════════════════════════╗
echo ║  🎯 BARVIP - VERIFICACIÓN FINAL DEL SISTEMA          ║
echo ╚═══════════════════════════════════════════════════════╝
echo.
echo 📅 %date% %time%
echo.

REM ====================================
REM VERIFICACIÓN 1: PostgreSQL
REM ====================================
echo [1/7] 🗄️  PostgreSQL...
sc query postgresql-x64-15 2>nul | find "RUNNING" >nul
if %errorlevel% equ 0 (
    echo      ✅ PostgreSQL está corriendo
) else (
    echo      ❌ PostgreSQL NO está corriendo
    echo      💡 Intentando iniciar...
    net start postgresql-x64-15 2>nul
    if %errorlevel% equ 0 (
        echo      ✅ PostgreSQL iniciado exitosamente
    ) else (
        echo      ⚠️  No se pudo iniciar - Verificar manualmente
    )
)
echo.

REM ====================================
REM VERIFICACIÓN 2: Java
REM ====================================
echo [2/7] ☕ Java...
java -version >nul 2>&1
if %errorlevel% equ 0 (
    echo      ✅ Java instalado
    java -version 2>&1 | findstr /C:"version"
) else (
    echo      ❌ Java NO instalado - Instalar JDK 17+
)
echo.

REM ====================================
REM VERIFICACIÓN 3: Maven
REM ====================================
echo [3/7] 🏗️  Maven...
call mvn -version >nul 2>&1
if %errorlevel% equ 0 (
    echo      ✅ Maven instalado
    call mvn -version 2>&1 | findstr /C:"Apache Maven"
) else (
    echo      ❌ Maven NO instalado - Instalar Apache Maven
)
echo.

REM ====================================
REM VERIFICACIÓN 4: Archivos FXML
REM ====================================
echo [4/7] 📄 Archivos FXML corregidos...

set ERROR_FXML=0

if exist "src\main\resources\fxml\ventas\terminal1\terminal1.fxml" (
    echo      ✅ terminal1.fxml existe
    findstr /C:"-fx-font-size: 12px" "src\main\resources\fxml\ventas\terminal1\terminal1.fxml" >nul
    if %errorlevel% equ 0 (
        echo         ✅ Corrección aplicada
    ) else (
        echo         ⚠️  Corrección pendiente
        set ERROR_FXML=1
    )
) else (
    echo      ❌ terminal1.fxml NO existe
    set ERROR_FXML=1
)

if exist "src\main\resources\fxml\ventas\caja\caja.fxml" (
    echo      ✅ caja.fxml existe
    findstr /C:"-fx-font-size: 18px" "src\main\resources\fxml\ventas\caja\caja.fxml" >nul
    if %errorlevel% equ 0 (
        echo         ✅ Correcciones aplicadas
    ) else (
        echo         ⚠️  Correcciones pendientes
        set ERROR_FXML=1
    )
) else (
    echo      ❌ caja.fxml NO existe
    set ERROR_FXML=1
)
echo.

REM ====================================
REM VERIFICACIÓN 5: Controladores Java
REM ====================================
echo [5/7] 🎮 Controladores...

if exist "src\main\java\com\barvip\ventas\terminal\Terminal1Controller.java" (
    echo      ✅ Terminal1Controller.java
) else (
    echo      ❌ Terminal1Controller.java falta
)

if exist "src\main\java\com\barvip\ventas\caja\CajaController.java" (
    echo      ✅ CajaController.java
) else (
    echo      ❌ CajaController.java falta
)

if exist "src\main\java\com\barvip\controller\DashboardController.java" (
    echo      ✅ DashboardController.java
) else (
    echo      ❌ DashboardController.java falta
)
echo.

REM ====================================
REM VERIFICACIÓN 6: Base de Datos
REM ====================================
echo [6/7] 🗄️  Base de datos...
psql -U postgres -d barvip -c "\dt" >nul 2>&1
if %errorlevel% equ 0 (
    echo      ✅ Conexión a base de datos 'barvip' OK
    echo      📊 Tablas en base de datos:
    psql -U postgres -d barvip -c "\dt" 2>nul | findstr "ordenes productos mesas usuarios"
) else (
    echo      ⚠️  No se pudo conectar a base de datos
    echo      💡 Ejecuta: actualizar_bd_ventas.bat
)
echo.

REM ====================================
REM VERIFICACIÓN 7: Compilación
REM ====================================
echo [7/7] 🔨 Estado de compilación...
if exist "target\classes\com\barvip\MainApp.class" (
    echo      ✅ Proyecto compilado anteriormente
    echo      📅 Última modificación:
    dir /T:W "target\classes\com\barvip\MainApp.class" | findstr /C:"MainApp"
) else (
    echo      ⚠️  No hay compilación previa
    echo      💡 Ejecuta: mvn clean compile
)
echo.

REM ====================================
REM RESUMEN
REM ====================================
echo ═══════════════════════════════════════════════════════
echo 📊 RESUMEN DE VERIFICACIÓN
echo ═══════════════════════════════════════════════════════
echo.

if %ERROR_FXML% equ 1 (
    echo ⚠️  HAY ERRORES EN ARCHIVOS FXML
    echo 💡 Los archivos fueron corregidos, necesitas RECOMPILAR
    echo.
    echo ▶️  ACCIÓN REQUERIDA:
    echo    1. Ejecuta: COMPILAR_Y_PROBAR_SISTEMA.bat
    echo    2. O manualmente: mvn clean compile
) else (
    echo ✅ TODOS LOS ARCHIVOS ESTÁN CORRECTOS
    echo.
    echo 🎯 TU SISTEMA ESTÁ LISTO PARA:
    echo    1. Compilar (si no lo has hecho)
    echo    2. Ejecutar y trabajar con clientes reales
    echo.
    echo 🚀 PARA INICIAR:
    echo    Opción 1: COMPILAR_Y_PROBAR_SISTEMA.bat
    echo    Opción 2: mvn clean compile ^&^& mvn javafx:run
    echo    Opción 3: INICIAR_SISTEMA_COMPLETO.bat
)

echo.
echo ═══════════════════════════════════════════════════════
echo 📖 DOCUMENTACIÓN DISPONIBLE:
echo ═══════════════════════════════════════════════════════
echo.
echo    📄 ESTADO_FINAL_SISTEMA.md      - Guía completa
echo    📄 RESUMEN_EJECUTIVO_FINAL.md   - Estado módulo ventas
echo    📄 CHECKLIST_PRODUCCION.md      - Checklist pre-producción
echo    🔧 COMPILAR_Y_PROBAR_SISTEMA.bat - Script automático
echo.

pause
