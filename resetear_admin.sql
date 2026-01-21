-- ============================================================================
-- RESETEAR CONTRASEÑA DE ADMIN
-- ============================================================================
-- Este script actualiza la contraseña del usuario admin a "admin"
-- Hash BCrypt generado para "admin": $2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   RESETEANDO CONTRASEÑA DE ADMIN'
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

-- Actualizar contraseña (hash BCrypt de "admin")
UPDATE usuarios 
SET password_hash = '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE username = 'admin';

\echo ''
\echo '✅ Contraseña actualizada exitosamente'
\echo ''
\echo 'Credenciales:'
\echo '  Usuario: admin'
\echo '  Contraseña: admin'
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
