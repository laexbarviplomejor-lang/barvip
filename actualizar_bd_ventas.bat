@echo off
chcp 65001 > nul
echo ========================================
echo ACTUALIZAR BASE DE DATOS - MÓDULO VENTAS
echo Sistema BARVIP Multiterminal
echo ========================================
echo.

echo 📊 Ejecutando script SQL...
echo.

psql -U postgres -d barvip -f sql\crear_tablas_ventas.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Base de datos actualizada exitosamente
    echo.
    echo Las siguientes tablas fueron creadas/actualizadas:
    echo   - ordenes
    echo   - orden_detalles
    echo   - orden_pagos
    echo   - terminal_sesiones
    echo.
    echo Productos de prueba insertados:
    echo   - Cerveza Pilsener
    echo   - Hamburguesa Clásica
    echo   - Café Americano
    echo   - Margarita
    echo   - Nachos con Queso
    echo.
) else (
    echo.
    echo ❌ ERROR actualizando base de datos
    echo.
    echo Verifica:
    echo   1. PostgreSQL está corriendo
    echo   2. La base de datos 'barvip' existe
    echo   3. Las credenciales son correctas
    echo.
)

echo.
echo Presiona cualquier tecla para continuar...
pause >nul
