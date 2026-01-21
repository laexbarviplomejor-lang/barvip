-- ============================================================================
-- BAR VIP - MIGRACIÓN DE CONTRASEÑAS A BCRYPT
-- ============================================================================
-- PROPÓSITO: Preparar base de datos para hashear contraseñas
-- EJECUTAR: psql -U postgres -d barvip -f sql\01_migracion_passwords_bcrypt.sql
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   BAR VIP - PREPARANDO MIGRACIÓN DE CONTRASEÑAS'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

BEGIN;

-- PASO 1: Crear columna temporal para respaldo
\echo '📦 Creando columna de respaldo...'
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS password_plain_backup VARCHAR(255);

-- PASO 2: Respaldar contraseñas actuales
\echo '💾 Respaldando contraseñas actuales...'
UPDATE usuarios 
SET password_plain_backup = password_hash 
WHERE password_plain_backup IS NULL;

-- PASO 3: Verificar respaldo
DO $$
DECLARE
    backup_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO backup_count 
    FROM usuarios 
    WHERE password_plain_backup IS NOT NULL;
    
    RAISE NOTICE '✅ Respaldo creado para % usuarios', backup_count;
END $$;

COMMIT;

-- PASO 4: Mostrar estado actual
\echo ''
\echo 'Estado actual de contraseñas:'
\echo ''

SELECT 
    username,
    CASE 
        WHEN LENGTH(password_hash) = 60 AND password_hash LIKE '$2%' 
        THEN '✅ YA HASHEADO'
        ELSE '⚠️  TEXTO PLANO'
    END as estado_password,
    activo,
    rol
FROM usuarios
ORDER BY id;

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   PREPARACIÓN COMPLETADA ✅'
\echo '═══════════════════════════════════════════════════════════'
\echo ''
\echo 'Siguiente paso: Ejecutar SetupPasswordsMigration.java'
\echo ''