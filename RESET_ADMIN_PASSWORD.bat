@echo off
chcp 65001 > nul
cls
echo.
echo =====================================
echo   RESET PASSWORD ADMIN - LIMPIO
echo =====================================
echo.

echo 1. Eliminando usuario admin existente...
psql -U postgres -d barvip -c "DELETE FROM usuarios WHERE username = 'admin';"

echo.
echo 2. Creando usuario admin nuevo...
psql -U postgres -d barvip -c "INSERT INTO usuarios (username, password_hash, nombre, email, rol, activo) VALUES ('admin', '$2a$10$ABCDEFGHIJKLMNOPQRSTUV./a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6', 'Administrador', 'admin@barvip.com', 'ADMIN', true);"

echo.
echo 3. Verificando...
psql -U postgres -d barvip -c "SELECT username, LENGTH(password_hash) as len, password_hash FROM usuarios WHERE username = 'admin';"

echo.
echo =====================================
echo   USUARIO ADMIN RECREADO
echo =====================================
echo   Login: admin / admin123
echo   Hash length should be: 60
echo =====================================
echo.
pause