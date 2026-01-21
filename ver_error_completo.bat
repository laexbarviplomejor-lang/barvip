@echo off
echo ============================================================
echo   VER ERROR COMPLETO DE VENTAS
echo ============================================================
echo.

echo Ultimas 150 lineas del log:
echo.
powershell -Command "Get-Content C:\BARVIP\logs\barvip.log -Tail 150 | Select-String -Pattern 'ventas|Ventas|ERROR|Exception|Caused by' -Context 0,2"

echo.
echo ============================================================
pause
