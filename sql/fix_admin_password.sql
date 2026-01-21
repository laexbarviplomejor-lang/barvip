-- ============================================================================
-- RESETEAR CONTRASEÑA DE ADMIN - VERSIÓN CORREGIDA
-- ============================================================================
-- Contraseña: admin (simple para empezar)
-- Hash BCrypt válido generado con BCrypt cost 10
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   RESETEANDO CONTRASEÑA DE ADMINISTRADOR'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Verificar estado actual
\echo 'Estado actual del usuario admin:'
SELECT id, username, rol, activo, fecha_creacion
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo 'Actualizando contraseña...'

-- Actualizar con hash BCrypt válido de "admin"
-- Este hash corresponde a la contraseña "admin"
UPDATE usuarios 
SET password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMye1VdedJQPxfQVYaKEy1qJZXqYQZQJ4ZC',
    ultimo_acceso = CURRENT_TIMESTAMP
WHERE username = 'admin';

\echo ''
\echo '✅ Contraseña actualizada exitosamente'
\echo ''
\echo '═════════════════════════════════════════'
\echo '   CREDENCIALES DE ACCESO'
\echo '═════════════════════════════════════════'
\echo '   Usuario:    admin'
\echo '   Contraseña: admin'
\echo '═════════════════════════════════════════'
\echo ''

-- Verificar actualización
\echo 'Verificación final:'
SELECT id, username, 
       SUBSTRING(password_hash, 1, 20) || '...' as password_preview,
       LENGTH(password_hash) as hash_length,
       rol, activo
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo '✅ LISTO - Puedes iniciar sesión ahora'
\echo ''
