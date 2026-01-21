@echo off
echo ============================================================
echo   DIAGNOSTICO DE USUARIOS - BARVIP
echo ============================================================
echo.

psql -U postgres -d barvip -c "SELECT username, LEFT(password_hash, 30) || '...' as hash_preview, rol, activo, fecha_creacion FROM usuarios ORDER BY id;"

echo.
echo ============================================================
echo   VERIFICACION DE HASH BCRYPT
echo ============================================================
echo.
echo Un hash BCrypt valido debe:
echo   - Empezar con $2a$ o $2b$ o $2y$
echo   - Tener exactamente 60 caracteres
echo.

psql -U postgres -d barvip -c "SELECT username, CASE WHEN LENGTH(password_hash) = 60 AND password_hash LIKE '$2%' THEN '✓ VALIDO' ELSE '✗ INVALIDO' END as estado_hash FROM usuarios;"

echo.
pause
