@echo off
chcp 65001 > nul
cls

echo ================================================
echo    🔧 BARVIP - COMPILACIÓN Y PRUEBA COMPLETA
echo ================================================
echo.
echo 📅 Fecha: %date% %time%
echo.

REM ===== PASO 1: VERIFICAR POSTGRESQL =====
echo [1/6] 🗄️  Verificando PostgreSQL...
sc query postgresql-x64-15 | find "RUNNING" > nul
if %errorlevel% neq 0 (
    echo    ❌ PostgreSQL NO está corriendo
    echo    💡 Iniciando PostgreSQL...
    net start postgresql-x64-15
    if %errorlevel% neq 0 (
        echo    ⚠️  No se pudo iniciar PostgreSQL automáticamente
        echo    📌 Por favor, inicia PostgreSQL manualmente
        pause
        exit /b 1
    )
)
echo    ✅ PostgreSQL está corriendo
echo.

REM ===== PASO 2: VERIFICAR JAVA Y MAVEN =====
echo [2/6] ☕ Verificando Java...
java -version > nul 2>&1
if %errorlevel% neq 0 (
    echo    ❌ Java NO está instalado
    echo    📌 Instala JDK 17 o superior
    pause
    exit /b 1
)
echo    ✅ Java instalado correctamente
echo.

echo [3/6] 🏗️  Verificando Maven...
call mvn -version > nul 2>&1
if %errorlevel% neq 0 (
    echo    ❌ Maven NO está instalado
    echo    📌 Instala Apache Maven
    pause
    exit /b 1
)
echo    ✅ Maven instalado correctamente
echo.

REM ===== PASO 3: LIMPIAR Y COMPILAR =====
echo [4/6] 🧹 Limpiando proyecto anterior...
call mvn clean
if %errorlevel% neq 0 (
    echo    ⚠️  Error al limpiar proyecto
    pause
    exit /b 1
)
echo    ✅ Proyecto limpiado
echo.

echo [5/6] 🔨 Compilando proyecto (puede tardar 1-2 minutos)...
call mvn compile
if %errorlevel% neq 0 (
    echo.
    echo    ❌ ERROR EN LA COMPILACIÓN
    echo    📋 Revisa los errores arriba
    echo.
    pause
    exit /b 1
)
echo    ✅ Compilación exitosa
echo.

REM ===== PASO 4: VERIFICAR ARCHIVOS CRÍTICOS =====
echo [6/6] 📋 Verificando archivos críticos...

set "CRITICAL_FILES_OK=1"

if not exist "src\main\resources\fxml\ventas\terminal1\terminal1.fxml" (
    echo    ❌ Falta: terminal1.fxml
    set "CRITICAL_FILES_OK=0"
)

if not exist "src\main\resources\fxml\ventas\caja\caja.fxml" (
    echo    ❌ Falta: caja.fxml
    set "CRITICAL_FILES_OK=0"
)

if not exist "target\classes\fxml\ventas\terminal1\terminal1.fxml" (
    echo    ❌ No se compiló: terminal1.fxml
    set "CRITICAL_FILES_OK=0"
)

if not exist "target\classes\fxml\ventas\caja\caja.fxml" (
    echo    ❌ No se compiló: caja.fxml
    set "CRITICAL_FILES_OK=0"
)

if "%CRITICAL_FILES_OK%"=="0" (
    echo.
    echo    ⚠️  Faltan archivos críticos
    pause
    exit /b 1
)
echo    ✅ Todos los archivos críticos presentes
echo.

echo ================================================
echo    ✅ SISTEMA LISTO PARA EJECUTAR
echo ================================================
echo.
echo 🚀 Opciones:
echo    1. Ejecutar ahora (mvn javafx:run)
echo    2. Solo compilar (ya hecho)
echo    3. Salir
echo.
set /p "OPCION=Selecciona una opción (1/2/3): "

if "%OPCION%"=="1" (
    echo.
    echo 🚀 Iniciando BARVIP...
    echo.
    call mvn javafx:run
) else if "%OPCION%"=="2" (
    echo.
    echo ✅ Compilación completa. Ejecuta manualmente con: mvn javafx:run
) else (
    echo.
    echo 👋 Saliendo...
)

echo.
pause
