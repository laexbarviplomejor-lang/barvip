@echo off
cls
echo ========================================
echo  RECOMPILANDO - COPIANDO VENTAS.FXML
echo ========================================
echo.
cd C:\BARVIP
call mvn compile
echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo  ✅ COMPILACION EXITOSA
    echo ========================================
    echo.
    echo El archivo ventas.fxml ya esta en target/classes/fxml/
    echo Ahora ejecuta la aplicacion con: mvn javafx:run
) else (
    echo  ❌ ERROR EN LA COMPILACION
    echo ========================================
)
echo.
pause
