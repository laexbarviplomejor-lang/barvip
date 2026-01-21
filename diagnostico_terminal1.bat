@echo off
echo.
echo ════════════════════════════════════════════════════════
echo   DIAGNOSTICO PRE-EJECUCION - TERMINAL 1
echo ════════════════════════════════════════════════════════
echo.

cd /d C:\BARVIP

set ERRORES=0

REM ===== VERIFICAR JAVA =====
echo [✓] Verificando Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo   [X] Java NO instalado
    set /a ERRORES+=1
) else (
    for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
        echo   [OK] Java %%g instalado
    )
)

REM ===== VERIFICAR MAVEN =====
echo [✓] Verificando Maven...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo   [X] Maven NO instalado
    set /a ERRORES+=1
) else (
    for /f "tokens=3" %%g in ('mvn -version ^| findstr "Apache Maven"') do (
        echo   [OK] Maven %%g instalado
    )
)

REM ===== VERIFICAR POSTGRESQL =====
echo [✓] Verificando PostgreSQL...
psql --version >nul 2>&1
if errorlevel 1 (
    echo   [!] PostgreSQL CLI no encontrado (puede estar instalado sin estar en PATH)
) else (
    for /f "tokens=3" %%g in ('psql --version') do (
        echo   [OK] PostgreSQL %%g instalado
    )
)

sc query postgresql-x64-15 | find "RUNNING" >nul 2>&1
if errorlevel 1 (
    echo   [X] Servicio PostgreSQL NO corriendo
    set /a ERRORES+=1
) else (
    echo   [OK] Servicio PostgreSQL corriendo
)

REM ===== VERIFICAR ARCHIVOS CLAVE =====
echo.
echo [✓] Verificando archivos del proyecto...

if exist "src\main\java\com\barvip\ventas\TestTerminal1.java" (
    echo   [OK] TestTerminal1.java
) else (
    echo   [X] TestTerminal1.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\terminal\Terminal1Controller.java" (
    echo   [OK] Terminal1Controller.java
) else (
    echo   [X] Terminal1Controller.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\terminal\TerminalBaseController.java" (
    echo   [OK] TerminalBaseController.java
) else (
    echo   [X] TerminalBaseController.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\resources\fxml\ventas\terminal1\terminal1.fxml" (
    echo   [OK] terminal1.fxml
) else (
    echo   [X] terminal1.fxml NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\shared\CarritoService.java" (
    echo   [OK] CarritoService.java
) else (
    echo   [X] CarritoService.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\shared\OrdenService.java" (
    echo   [OK] OrdenService.java
) else (
    echo   [X] OrdenService.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\core\TerminalManager.java" (
    echo   [OK] TerminalManager.java
) else (
    echo   [X] TerminalManager.java NO encontrado
    set /a ERRORES+=1
)

if exist "src\main\java\com\barvip\ventas\core\TerminalSession.java" (
    echo   [OK] TerminalSession.java
) else (
    echo   [X] TerminalSession.java NO encontrado
    set /a ERRORES+=1
)

REM ===== VERIFICAR COMPILACION =====
echo.
echo [✓] Verificando compilacion previa...
if exist "target\classes\com\barvip\ventas\TestTerminal1.class" (
    echo   [OK] Proyecto previamente compilado
) else (
    echo   [!] Proyecto NO compilado - se compilara al ejecutar
)

REM ===== VERIFICAR DEPENDENCIAS =====
echo.
echo [✓] Verificando pom.xml...
if exist "pom.xml" (
    echo   [OK] pom.xml encontrado
    findstr "javafx" pom.xml >nul 2>&1
    if errorlevel 1 (
        echo   [!] JavaFX podria no estar configurado en pom.xml
    ) else (
        echo   [OK] JavaFX configurado en pom.xml
    )
) else (
    echo   [X] pom.xml NO encontrado
    set /a ERRORES+=1
)

REM ===== RESUMEN =====
echo.
echo ════════════════════════════════════════════════════════
if %ERRORES%==0 (
    echo   ✅ DIAGNOSTICO EXITOSO - LISTO PARA EJECUTAR
    echo ════════════════════════════════════════════════════════
    echo.
    echo   TODO CONFIGURADO CORRECTAMENTE
    echo.
    echo   SIGUIENTE PASO:
    echo   ejecutar_terminal1_completo.bat
) else (
    echo   ❌ DIAGNOSTICO CON ERRORES - %ERRORES% error^(es^) encontrado^(s^)
    echo ════════════════════════════════════════════════════════
    echo.
    echo   CORRIJA LOS ERRORES ARRIBA ANTES DE EJECUTAR
    echo.
    echo   AYUDA:
    echo   - Java/Maven: Instalar y agregar a PATH
    echo   - PostgreSQL: Iniciar con: net start postgresql-x64-15
    echo   - Archivos faltantes: Revisar estructura del proyecto
)
echo.
pause
