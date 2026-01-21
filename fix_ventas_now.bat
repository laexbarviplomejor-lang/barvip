@echo off
echo ========================================
echo  SOLUCION DEFINITIVA - MODULO VENTAS
echo ========================================
echo.
echo Paso 1: Creando backup del archivo actual...
copy "src\main\resources\fxml\ventas.fxml" "src\main\resources\fxml\ventas.fxml.backup_%DATE:~-4,4%%DATE:~-10,2%%DATE:~-7,2%_%TIME:~0,2%%TIME:~3,2%%TIME:~6,2%" >nul 2>&1

echo Paso 2: Reemplazando con version funcional minimal...
copy /Y "src\main\resources\fxml\ventas_MINIMAL_WORKING.fxml" "src\main\resources\fxml\ventas.fxml"

echo Paso 3: Recompilando proyecto...
call mvn clean compile -DskipTests

echo.
echo ========================================
echo  Solucion aplicada. Presione cualquier tecla para ejecutar...
echo ========================================
pause

echo.
echo Ejecutando BARVIP...
call mvn javafx:run

pause
