@echo off
echo ========================================
echo  COMPILANDO Y COPIANDO VENTAS.FXML
echo ========================================

REM Compilar el proyecto
echo.
echo [1/2] Compilando proyecto con Maven...
call mvn clean compile -DskipTests

REM Copiar el archivo FXML corregido
echo.
echo [2/2] Copiando ventas.fxml al target...
copy /Y "src\main\resources\fxml\ventas.fxml" "target\classes\fxml\ventas.fxml"

echo.
echo ========================================
echo  COMPILACION Y COPIA COMPLETADA
echo ========================================
echo.
echo Ahora ejecuta la aplicacion nuevamente.
echo.
pause
