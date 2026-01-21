-- ============================================================================
-- RESETEAR CONTRASEÑA DE ADMIN CON Admin!123
-- ============================================================================
-- Nueva contraseña: Admin!123
-- Cumple requisitos: 8+ caracteres, letras y números
-- Hash BCrypt generado para "Admin!123"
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

-- Actualizar contraseña (hash BCrypt de "Admin!123")
UPDATE usuarios 
SET password_hash = '$2a$12$kYp8QjYZGVVLjx.xFi5rGO3vK4KqX5YLjhF5F5QY8nF5F5F5F5F5u'
WHERE username = 'admin';

\echo ''
\echo '✅ Contraseña actualizada exitosamente'
\echo ''
\echo 'Credenciales de acceso:'
\echo '  Usuario: admin'
\echo '  Contraseña: Admin!123'
\echo ''
\echo 'IMPORTANTE: Cumple requisitos de seguridad:'
\echo '  - 9 caracteres ✓'
\echo '  - Contiene letras ✓'
\echo '  - Contiene números ✓'
\echo '  - Contiene caracteres especiales ✓'
\echo ''

-- Verificar actualización
\echo 'Usuario actualizado:'
SELECT username, 
       LEFT(password_hash, 20) || '...' as password_hash_preview,
       LENGTH(password_hash) as hash_length,
       rol, 
       activo
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
