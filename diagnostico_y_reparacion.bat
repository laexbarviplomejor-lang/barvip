@echo off
chcp 65001 >nul
cls
echo ╔════════════════════════════════════════════════════════════════╗
echo ║     🔧 SISTEMA DE DIAGNÓSTICO Y REPARACIÓN - BARVIP 🔧       ║
echo ╚════════════════════════════════════════════════════════════════╝
echo.

echo 📋 INICIANDO DIAGNÓSTICO COMPLETO...
echo.

echo ════════════════════════════════════════════════════════════════
echo  PASO 1: Verificando PostgreSQL
echo ════════════════════════════════════════════════════════════════

where psql >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ PostgreSQL no está instalado o no está en el PATH
    echo.
    echo 💡 SOLUCIÓN:
    echo    1. Instalar PostgreSQL desde: https://www.postgresql.org/download/
    echo    2. Durante instalación, recordar la contraseña del usuario postgres
    echo    3. Agregar PostgreSQL al PATH del sistema
    echo.
    pause
    exit /b 1
) else (
    echo ✅ PostgreSQL encontrado
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  PASO 2: Verificando servicio PostgreSQL
echo ════════════════════════════════════════════════════════════════

sc query postgresql-x64-16 | find "RUNNING" >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Servicio PostgreSQL no está corriendo
    echo 🔄 Intentando iniciar servicio...
    net start postgresql-x64-16 >nul 2>&1
    if %errorlevel% neq 0 (
        echo ❌ No se pudo iniciar el servicio automáticamente
        echo.
        echo 💡 SOLUCIÓN MANUAL:
        echo    1. Abrir Servicios de Windows (services.msc)
        echo    2. Buscar el servicio de PostgreSQL
        echo    3. Iniciarlo manualmente
        echo.
        pause
        exit /b 1
    ) else (
        echo ✅ Servicio iniciado correctamente
    )
) else (
    echo ✅ Servicio PostgreSQL está corriendo
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  PASO 3: Verificando base de datos
echo ════════════════════════════════════════════════════════════════

echo 🔍 Verificando si existe la base de datos 'barvip'...

psql -U postgres -lqt | findstr /C:"barvip" >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Base de datos 'barvip' no existe
    echo 🔨 Creando base de datos...
    
    psql -U postgres -c "CREATE DATABASE barvip;" >nul 2>&1
    if %errorlevel% neq 0 (
        echo ❌ Error al crear base de datos
        echo.
        echo 💡 POSIBLES CAUSAS:
        echo    1. Contraseña incorrecta
        echo    2. Usuario postgres sin permisos
        echo    3. PostgreSQL no está configurado correctamente
        echo.
        echo 🔧 Intente crear la BD manualmente:
        echo    psql -U postgres
        echo    CREATE DATABASE barvip;
        echo.
        pause
        exit /b 1
    ) else (
        echo ✅ Base de datos 'barvip' creada correctamente
    )
) else (
    echo ✅ Base de datos 'barvip' ya existe
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  PASO 4: Verificando Java y Maven
echo ════════════════════════════════════════════════════════════════

where java >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java no está instalado o no está en el PATH
    echo.
    echo 💡 SOLUCIÓN:
    echo    1. Descargar e instalar JDK 17 o superior
    echo    2. Configurar JAVA_HOME en variables de entorno
    echo.
    pause
    exit /b 1
) else (
    echo ✅ Java encontrado
    java -version
)

echo.
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven no está instalado o no está en el PATH
    echo.
    echo 💡 SOLUCIÓN:
    echo    1. Descargar Maven desde: https://maven.apache.org/download.cgi
    echo    2. Extraer y agregar bin\ al PATH
    echo    3. Configurar M2_HOME en variables de entorno
    echo.
    pause
    exit /b 1
) else (
    echo ✅ Maven encontrado
    mvn -version
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  PASO 5: Limpiando proyecto
echo ════════════════════════════════════════════════════════════════

if exist "target\" (
    echo 🗑️  Eliminando carpeta target...
    rmdir /s /q target
    echo ✅ Carpeta target eliminada
) else (
    echo ℹ️  No hay carpeta target para limpiar
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  PASO 6: Compilando proyecto
echo ════════════════════════════════════════════════════════════════

echo 🔨 Compilando con Maven...
echo.

call mvn clean compile

if %errorlevel% neq 0 (
    echo.
    echo ❌ ERROR EN LA COMPILACIÓN
    echo.
    echo 💡 POSIBLES CAUSAS:
    echo    1. Errores de sintaxis en el código
    echo    2. Dependencias faltantes
    echo    3. Problemas con Maven
    echo.
    echo 📋 Revisa los errores arriba para más detalles
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ COMPILACIÓN EXITOSA
echo.

echo ════════════════════════════════════════════════════════════════
echo  PASO 7: Verificando archivos críticos
echo ════════════════════════════════════════════════════════════════

set CRITICAL_ERROR=0

if not exist "src\main\resources\application.properties" (
    echo ❌ Falta: application.properties
    set CRITICAL_ERROR=1
) else (
    echo ✅ application.properties OK
)

if not exist "src\main\resources\fxml\login.fxml" (
    echo ❌ Falta: login.fxml
    set CRITICAL_ERROR=1
) else (
    echo ✅ login.fxml OK
)

if not exist "src\main\resources\fxml\dashboard.fxml" (
    echo ❌ Falta: dashboard.fxml
    set CRITICAL_ERROR=1
) else (
    echo ✅ dashboard.fxml OK
)

if not exist "src\main\resources\fxml\ventas.fxml" (
    echo ❌ Falta: ventas.fxml
    set CRITICAL_ERROR=1
) else (
    echo ✅ ventas.fxml OK
)

if not exist "src\main\java\com\barvip\config\DatabaseConfig.java" (
    echo ❌ Falta: DatabaseConfig.java
    set CRITICAL_ERROR=1
) else (
    echo ✅ DatabaseConfig.java OK
)

if %CRITICAL_ERROR% equ 1 (
    echo.
    echo ❌ Faltan archivos críticos del proyecto
    echo.
    pause
    exit /b 1
)

echo.
echo ════════════════════════════════════════════════════════════════
echo  RESUMEN DEL DIAGNÓSTICO
echo ════════════════════════════════════════════════════════════════
echo.
echo ✅ PostgreSQL: Instalado y funcionando
echo ✅ Base de datos: Creada y accesible
echo ✅ Java: Instalado y configurado
echo ✅ Maven: Instalado y configurado
echo ✅ Compilación: Exitosa
echo ✅ Archivos críticos: Presentes
echo.
echo ╔════════════════════════════════════════════════════════════════╗
echo ║                 🎉 SISTEMA LISTO PARA USAR 🎉                 ║
echo ╚════════════════════════════════════════════════════════════════╝
echo.
echo 📌 CREDENCIALES POR DEFECTO:
echo    Usuario: admin
echo    Contraseña: admin
echo.
echo 📌 CONFIGURACIÓN DE BD:
echo    Host: localhost
echo    Puerto: 5432
echo    Base de datos: barvip
echo    Usuario: postgres
echo    Contraseña: Malt327
echo.

:MENU
echo ════════════════════════════════════════════════════════════════
echo  ¿Qué deseas hacer?
echo ════════════════════════════════════════════════════════════════
echo.
echo  1. 🚀 Ejecutar aplicación BARVIP
echo  2. 🔄 Recompilar proyecto
echo  3. 📊 Ver logs de la aplicación
echo  4. 🗄️  Verificar tablas de la base de datos
echo  5. 🚪 Salir
echo.
set /p OPCION="Selecciona una opción (1-5): "

if "%OPCION%"=="1" goto EJECUTAR
if "%OPCION%"=="2" goto RECOMPILAR
if "%OPCION%"=="3" goto LOGS
if "%OPCION%"=="4" goto VERIFICAR_BD
if "%OPCION%"=="5" goto FIN

echo ❌ Opción inválida
goto MENU

:EJECUTAR
echo.
echo ════════════════════════════════════════════════════════════════
echo  🚀 EJECUTANDO BARVIP...
echo ════════════════════════════════════════════════════════════════
echo.
echo ℹ️  La aplicación se está iniciando...
echo ℹ️  Presiona Ctrl+C para detener
echo.
call mvn javafx:run
goto MENU

:RECOMPILAR
echo.
echo ════════════════════════════════════════════════════════════════
echo  🔄 RECOMPILANDO PROYECTO...
echo ════════════════════════════════════════════════════════════════
echo.
call mvn clean compile
if %errorlevel% equ 0 (
    echo ✅ Recompilación exitosa
) else (
    echo ❌ Error en la recompilación
)
echo.
pause
goto MENU

:LOGS
echo.
echo ════════════════════════════════════════════════════════════════
echo  📊 ÚLTIMAS 50 LÍNEAS DEL LOG
echo ════════════════════════════════════════════════════════════════
echo.
if exist "logs\barvip.log" (
    powershell -Command "Get-Content logs\barvip.log -Tail 50"
) else (
    echo ⚠️  No se encontró archivo de log
)
echo.
pause
goto MENU

:VERIFICAR_BD
echo.
echo ════════════════════════════════════════════════════════════════
echo  🗄️  VERIFICANDO TABLAS EN LA BASE DE DATOS
echo ════════════════════════════════════════════════════════════════
echo.
psql -U postgres -d barvip -c "\dt"
echo.
echo Cantidad de registros en cada tabla:
echo.
psql -U postgres -d barvip -c "SELECT 'usuarios' as tabla, COUNT(*) as registros FROM usuarios UNION ALL SELECT 'productos', COUNT(*) FROM productos UNION ALL SELECT 'categorias', COUNT(*) FROM categorias UNION ALL SELECT 'mesas', COUNT(*) FROM mesas UNION ALL SELECT 'ordenes', COUNT(*) FROM ordenes;"
echo.
pause
goto MENU

:FIN
echo.
echo 👋 ¡Hasta pronto!
echo.
exit /b 0
