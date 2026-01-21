@echo off
echo ============================================================
echo   VER LOGS DE ERROR - MODULO VENTAS
echo ============================================================
echo.
echo Mostrando ultimas 100 lineas del log...
echo.

powershell -Command "Get-Content C:\BARVIP\logs\barvip.log -Tail 100"

echo.
echo ============================================================
pause
