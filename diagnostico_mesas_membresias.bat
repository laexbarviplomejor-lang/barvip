@echo off
echo ============================================================
echo   DIAGNOSTICO DE MESAS Y MEMBRESIAS
echo ============================================================
echo.

echo Verificando mesas en la base de datos...
psql -U postgres -d barvip -c "SELECT COUNT(*) as total_mesas, COUNT(*) FILTER (WHERE estado = 'DISPONIBLE') as disponibles FROM mesas;"

echo.
echo Primeras 5 mesas:
psql -U postgres -d barvip -c "SELECT numero_mesa, ubicacion, capacidad, estado FROM mesas LIMIT 5;"

echo.
echo ============================================================
echo.

echo Verificando membresias en la base de datos...
psql -U postgres -d barvip -c "SELECT COUNT(*) as total_membresias, COUNT(*) FILTER (WHERE estado = 'ACTIVA') as activas FROM membresias;"

echo.
echo Primeras 5 membresias:
psql -U postgres -d barvip -c "SELECT codigo_qr, nombre_completo, tipo_membresia, estado FROM membresias LIMIT 5;"

echo.
echo ============================================================
pause
