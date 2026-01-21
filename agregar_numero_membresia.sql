-- ============================================================================
-- AGREGAR COLUMNA NUMERO_MEMBRESIA
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   AGREGANDO COLUMNA NUMERO_MEMBRESIA'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Agregar columna numero_membresia
ALTER TABLE membresias 
ADD COLUMN IF NOT EXISTS numero_membresia VARCHAR(20);

-- Generar números de membresía para las existentes
UPDATE membresias 
SET numero_membresia = 'MEM-' || LPAD(id::text, 5, '0')
WHERE numero_membresia IS NULL;

-- Hacer la columna NOT NULL después de llenarla
ALTER TABLE membresias 
ALTER COLUMN numero_membresia SET NOT NULL;

-- Agregar constraint único
ALTER TABLE membresias 
ADD CONSTRAINT membresias_numero_membresia_key UNIQUE (numero_membresia);

-- Crear índice
CREATE INDEX IF NOT EXISTS idx_membresias_numero ON membresias(numero_membresia);

\echo ''
\echo '✅ Columna numero_membresia agregada exitosamente'
\echo ''

-- Verificar
\echo 'Membresías con números asignados:'
SELECT id, codigo_qr, numero_membresia, nombre_completo, tipo_membresia
FROM membresias
ORDER BY id;

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
