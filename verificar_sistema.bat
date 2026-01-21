@echo off
chcp 65001 > nul
cls
echo ================================================
echo 🔍 VERIFICACIÓN DEL SISTEMA
echo Sistema BARVIP - Módulo de Ventas
echo ================================================
echo.

set ERRORES=0

echo 1️⃣ Verificando PostgreSQL...
sc query postgresql-x64-15 >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo    ✅ PostgreSQL está instalado
) else (
    echo    ❌ PostgreSQL NO está instalado o el servicio tiene otro nombre
    set /a ERRORES+=1
)

echo.
echo 2️⃣ Verificando Java...
java -version >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo    ✅ Java está instalado
    java -version 2>&1 | findstr /R "version"
) else (
    echo    ❌ Java NO está instalado
    set /a ERRORES+=1
)

echo.
echo 3️⃣ Verificando Maven...
mvn -version >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo    ✅ Maven está instalado
    mvn -version 2>&1 | findstr "Apache Maven"
) else (
    echo    ❌ Maven NO está instalado
    set /a ERRORES+=1
)

echo.
echo 4️⃣ Verificando estructura del proyecto...

set ARCHIVOS_CRITICOS=0
set ARCHIVOS_ENCONTRADOS=0

if exist "src\main\java\com\barvip\ventas\terminal\Terminal1Controller.java" (
    echo    ✅ Terminal1Controller.java
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ Terminal1Controller.java NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

if exist "src\main\java\com\barvip\ventas\shared\CarritoService.java" (
    echo    ✅ CarritoService.java
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ CarritoService.java NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

if exist "src\main\java\com\barvip\ventas\shared\OrdenService.java" (
    echo    ✅ OrdenService.java
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ OrdenService.java NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

if exist "src\main\java\com\barvip\service\venta\VentaService.java" (
    echo    ✅ VentaService.java
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ VentaService.java NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

if exist "src\main\resources\fxml\ventas\terminal1\terminal1.fxml" (
    echo    ✅ terminal1.fxml
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ terminal1.fxml NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

if exist "sql\crear_tablas_ventas.sql" (
    echo    ✅ crear_tablas_ventas.sql
    set /a ARCHIVOS_ENCONTRADOS+=1
) else (
    echo    ❌ crear_tablas_ventas.sql NO ENCONTRADO
)
set /a ARCHIVOS_CRITICOS+=1

echo.
echo    Archivos críticos: %ARCHIVOS_ENCONTRADOS%/%ARCHIVOS_CRITICOS%

if %ARCHIVOS_ENCONTRADOS% NEQ %ARCHIVOS_CRITICOS% (
    set /a ERRORES+=1
)

echo.
echo 5️⃣ Verificando conexión a base de datos...
psql -U postgres -d barvip -c "SELECT 1;" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo    ✅ Conexión a base de datos 'barvip' exitosa
) else (
    echo    ❌ No se pudo conectar a la base de datos 'barvip'
    echo       Posibles causas:
    echo       - La base de datos no existe
    echo       - Credenciales incorrectas
    echo       - PostgreSQL no está corriendo
    set /a ERRORES+=1
)

echo.
echo 6️⃣ Verificando tablas necesarias...
psql -U postgres -d barvip -c "\dt" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo    ✅ Hay tablas en la base de datos
    
    psql -U postgres -d barvip -c "SELECT 1 FROM productos LIMIT 1;" >nul 2>&1
    if %ERRORLEVEL% EQU 0 (
        echo    ✅ Tabla 'productos' existe
    ) else (
        echo    ⚠️  Tabla 'productos' no existe o está vacía
        echo       Ejecuta: actualizar_bd_ventas.bat
    )
    
    psql -U postgres -d barvip -c "SELECT 1 FROM mesas LIMIT 1;" >nul 2>&1
    if %ERRORLEVEL% EQU 0 (
        echo    ✅ Tabla 'mesas' existe
    ) else (
        echo    ⚠️  Tabla 'mesas' no existe o está vacía
    )
) else (
    echo    ❌ No se pudieron verificar las tablas
    set /a ERRORES+=1
)

echo.
echo ================================================
echo RESULTADO DE LA VERIFICACIÓN
echo ================================================
echo.

if %ERRORES% EQU 0 (
    echo ✅ SISTEMA LISTO PARA USAR
    echo.
    echo Todo está configurado correctamente.
    echo Puedes ejecutar el sistema con:
    echo.
    echo    INICIAR_SISTEMA_COMPLETO.bat
    echo.
) else (
    echo ❌ SE ENCONTRARON %ERRORES% PROBLEMAS
    echo.
    echo Soluciones:
    echo.
    if %ARCHIVOS_ENCONTRADOS% NEQ %ARCHIVOS_CRITICOS% (
        echo - Archivos faltantes: Asegúrate de tener todos los archivos
    )
    echo - PostgreSQL: Instala y configura PostgreSQL
    echo - Java: Instala JDK 17 o superior
    echo - Maven: Instala Apache Maven
    echo - Base de datos: Ejecuta actualizar_bd_ventas.bat
    echo.
)

echo ================================================
echo.
pause
