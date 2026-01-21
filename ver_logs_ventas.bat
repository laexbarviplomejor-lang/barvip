@echo off
echo ============================================================
echo   VER ULTIMOS LOGS DE VENTAS
echo ============================================================
echo.
echo Mostrando ultimas 50 lineas del log...
echo.

type C:\BARVIP\logs\barvip.log | findstr /I "Ventas Mesa Membresia cargar" | more

echo.
echo ============================================================
echo   FIN DE LOGS
echo ============================================================
pause
