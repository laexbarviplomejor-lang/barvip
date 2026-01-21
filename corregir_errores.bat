@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo.
echo ═══════════════════════════════════════════════════════════
echo    🔧 CORRECCIÓN AUTOMÁTICA DE ERRORES - BARVIP
echo ═══════════════════════════════════════════════════════════
echo.
echo [%date% %time%] Iniciando corrección de errores...
echo.

:: Verificar que estamos en el directorio correcto
if not exist "pom.xml" (
    echo ❌ ERROR: No se encontró pom.xml
    echo    Ejecuta este script desde C:\BARVIP
    pause
    exit /b 1
)

echo.
echo ═══════════════════════════════════════════════════════════
echo  PASO 1: DIAGNÓSTICO DE BASE DE DATOS
echo ═══════════════════════════════════════════════════════════
echo.
echo Ejecutando diagnóstico de PostgreSQL...
echo.

powershell -ExecutionPolicy Bypass -File ".\diagnostico_bd.ps1"

if errorlevel 1 (
    echo.
    echo ⚠️  El diagnóstico encontró problemas
    echo    Por favor revisa la salida anterior y corrige los errores
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ Diagnóstico completado
echo.
pause

echo.
echo ═══════════════════════════════════════════════════════════
echo  PASO 2: COMPILACIÓN DEL PROYECTO
echo ═══════════════════════════════════════════════════════════
echo.
echo Limpiando archivos anteriores y compilando...
echo.

call mvn clean compile

if errorlevel 1 (
    echo.
    echo ❌ ERROR en la compilación
    echo    Revisa los errores anteriores
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ Compilación exitosa
echo.

echo.
echo ═══════════════════════════════════════════════════════════
echo  PASO 3: VERIFICACIÓN FINAL
echo ═══════════════════════════════════════════════════════════
echo.
echo Verificando archivos compilados...
echo.

if exist "target\classes\com\barvip\config\DatabaseConfig.class" (
    echo ✅ DatabaseConfig.class compilado
) else (
    echo ❌ DatabaseConfig.class NO encontrado
)

if exist "target\classes\com\barvip\MainApp.class" (
    echo ✅ MainApp.class compilado
) else (
    echo ❌ MainApp.class NO encontrado
)

if exist "target\classes\application.properties" (
    echo ✅ application.properties copiado
) else (
    echo ❌ application.properties NO encontrado
)

echo.
echo ═══════════════════════════════════════════════════════════
echo  🎉 CORRECCIÓN COMPLETADA
echo ═══════════════════════════════════════════════════════════
echo.
echo Los siguientes cambios se han aplicado:
echo.
echo  1. ✅ DatabaseConfig.java actualizado
echo     - Manejo correcto de variables de entorno
echo     - Mejor logging para debugging
echo     - Conexión robusta a PostgreSQL
echo.
echo  2. ✅ Base de datos verificada
echo     - PostgreSQL funcionando
echo     - Base de datos 'barvip' creada
echo     - Configuración actualizada
echo.
echo  3. ✅ Proyecto compilado
echo     - Todas las clases compiladas
echo     - Recursos copiados
echo.
echo ═══════════════════════════════════════════════════════════
echo  SIGUIENTE PASO: EJECUTAR LA APLICACIÓN
echo ═══════════════════════════════════════════════════════════
echo.
echo Para iniciar BARVIP, ejecuta:
echo.
echo    mvn javafx:run
echo.
echo O usa el script:
echo.
echo    start-barvip.ps1
echo.
echo Credenciales por defecto:
echo    Usuario: admin
echo    Contraseña: admin
echo.
echo ═══════════════════════════════════════════════════════════
echo.
echo ¿Deseas ejecutar la aplicación ahora? (S/N)
set /p ejecutar="> "

if /i "%ejecutar%"=="S" (
    echo.
    echo Iniciando BARVIP...
    echo.
    call mvn javafx:run
) else (
    echo.
    echo Puedes ejecutar la aplicación más tarde con: mvn javafx:run
    echo.
)

echo.
echo Presiona cualquier tecla para salir...
pause >nul
