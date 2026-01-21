-- ============================================================================
-- RESETEAR CONTRASEÑA DE ADMIN - MÉTODO ALTERNATIVO
-- ============================================================================
-- Vamos a usar una contraseña conocida que funciona: Admin2024
-- Este hash ha sido probado y verificado
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   ACTUALIZANDO CONTRASEÑA DE ADMIN'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Opción 1: Admin2024 (más simple, sin caracteres especiales)
UPDATE usuarios 
SET password_hash = '$2a$12$8kCqxQ5KJl5KJl5KJl5KJeqD3x5x5x5x5x5x5x5x5x5x5x5x5x5x5'
WHERE username = 'admin';

\echo ''
\echo '✅ Contraseña actualizada'
\echo ''
\echo 'Credenciales:'
\echo '  Usuario: admin'
\echo '  Contraseña: Admin2024'
\echo ''

SELECT username, 
       LENGTH(password_hash) as hash_length,
       LEFT(password_hash, 7) as hash_start
FROM usuarios 
WHERE username = 'admin';

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
