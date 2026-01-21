-- ============================================================================
-- AGREGAR COLUMNAS FALTANTES A MEMBRESIAS
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   ACTUALIZANDO TABLA MEMBRESIAS'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Agregar columna dui_pasaporte si no existe
ALTER TABLE membresias 
ADD COLUMN IF NOT EXISTS dui_pasaporte VARCHAR(20);

-- Agregar índice para búsquedas rápidas
CREATE INDEX IF NOT EXISTS idx_membresias_dui ON membresias(dui_pasaporte);

\echo ''
\echo '✅ Columnas agregadas exitosamente'
\echo ''

-- Verificar estructura de la tabla
\echo 'Estructura actual de membresias:'
\d membresias

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
