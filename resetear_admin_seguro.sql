-- ============================================================================
-- RESETEAR CONTRASEÑA DE ADMIN CON CONTRASEÑA SEGURA
-- ============================================================================
-- Nueva contraseña: Admin123
-- Cumple requisitos: 8+ caracteres, letras y números
-- Hash BCrypt generado para "Admin123"
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   RESETEANDO CONTRASEÑA DE ADMIN (SEGURA)'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Verificar usuario actual
\echo 'Usuario actual:'
SELECT username, 
       LEFT(password_hash, 20) || '...' as password_hash_preview,
       rol, 
       activo
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo 'Actualizando contraseña...'

-- Actualizar contraseña (hash BCrypt de "Admin123")
UPDATE usuarios 
SET password_hash = '$2a$12$LQv3c1yqBWVHxkd0LHAkCOdkjn8ewZQYnZzO7j.Gc9MTGGnYhKbQ6'
WHERE username = 'admin';

\echo ''
\echo '✅ Contraseña actualizada exitosamente'
\echo ''
\echo 'Credenciales de acceso:'
\echo '  Usuario: admin'
\echo '  Contraseña: Admin123'
\echo ''
\echo 'IMPORTANTE: Cumple requisitos de seguridad:'
\echo '  - 8 caracteres mínimo ✓'
\echo '  - Contiene letras ✓'
\echo '  - Contiene números ✓'
\echo ''

-- Verificar actualización
\echo 'Usuario actualizado:'
SELECT username, 
       LEFT(password_hash, 20) || '...' as password_hash_preview,
       rol, 
       activo
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
