-- ============================================================================
-- SINCRONIZAR TODAS LAS COLUMNAS FALTANTES - SOLUCIÓN COMPLETA
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   SINCRONIZANDO BASE DE DATOS COMPLETA'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

BEGIN;

-- ==================== TABLA MEMBRESIAS ====================
\echo '📋 Actualizando tabla MEMBRESIAS...'

ALTER TABLE membresias ADD COLUMN IF NOT EXISTS numero_membresia VARCHAR(20);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS fecha_nacimiento DATE;
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS dui_pasaporte VARCHAR(20);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS direccion TEXT;
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS ciudad VARCHAR(100);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS pais VARCHAR(100) DEFAULT 'El Salvador';
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS codigo_postal VARCHAR(10);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS empresa VARCHAR(150);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS cargo VARCHAR(100);
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS preferencias TEXT;
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS alergias TEXT;
ALTER TABLE membresias ADD COLUMN IF NOT EXISTS foto_url VARCHAR(255);

-- Generar números de membresía para registros existentes
UPDATE membresias 
SET numero_membresia = 'MEM-' || LPAD(id::text, 5, '0')
WHERE numero_membresia IS NULL;

-- Índices para membresías
CREATE INDEX IF NOT EXISTS idx_membresias_numero ON membresias(numero_membresia);
CREATE INDEX IF NOT EXISTS idx_membresias_dui ON membresias(dui_pasaporte);
CREATE INDEX IF NOT EXISTS idx_membresias_fecha_nac ON membresias(fecha_nacimiento);

\echo '✅ Tabla MEMBRESIAS actualizada'

-- ==================== TABLA PRODUCTOS ====================
\echo '📋 Actualizando tabla PRODUCTOS...'

ALTER TABLE productos ADD COLUMN IF NOT EXISTS codigo_interno VARCHAR(50);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS marca VARCHAR(100);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS proveedor VARCHAR(150);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS stock_maximo INTEGER;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS punto_reorden INTEGER;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS ubicacion_almacen VARCHAR(50);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS requiere_preparacion BOOLEAN DEFAULT false;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS tiempo_preparacion INTEGER; -- en minutos
ALTER TABLE productos ADD COLUMN IF NOT EXISTS disponible_delivery BOOLEAN DEFAULT true;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS tags TEXT;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS ingredientes TEXT;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS valor_nutricional TEXT;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS peso_neto DECIMAL(10,3);
ALTER TABLE productos ADD COLUMN IF NOT EXISTS volumen DECIMAL(10,3);

-- Índices para productos
CREATE INDEX IF NOT EXISTS idx_productos_codigo_interno ON productos(codigo_interno);
CREATE INDEX IF NOT EXISTS idx_productos_marca ON productos(marca);
CREATE INDEX IF NOT EXISTS idx_productos_proveedor ON productos(proveedor);
CREATE INDEX IF NOT EXISTS idx_productos_activo ON productos(activo) WHERE activo = true;

\echo '✅ Tabla PRODUCTOS actualizada'

-- ==================== TABLA USUARIOS ====================
\echo '📋 Actualizando tabla USUARIOS...'

ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS telefono VARCHAR(20);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS direccion TEXT;
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS foto_url VARCHAR(255);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS fecha_nacimiento DATE;
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS salario DECIMAL(10,2);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS comision_porcentaje DECIMAL(5,2);
ALTER TABLE usuarios ADD COLUMN IF NOT EXISTS horario TEXT;

\echo '✅ Tabla USUARIOS actualizada'

-- ==================== TABLA ORDENES ====================
\echo '📋 Actualizando tabla ORDENES...'

ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS metodo_entrega VARCHAR(20) DEFAULT 'MESA';
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS direccion_entrega TEXT;
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS costo_delivery DECIMAL(10,2) DEFAULT 0;
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS propina DECIMAL(10,2) DEFAULT 0;
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS comentarios_cliente TEXT;
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS tiempo_estimado INTEGER; -- minutos
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS hora_entrega_estimada TIMESTAMP;
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS calificacion INTEGER; -- 1-5
ALTER TABLE ordenes ADD COLUMN IF NOT EXISTS comentario_calificacion TEXT;

-- Índices para ordenes
CREATE INDEX IF NOT EXISTS idx_ordenes_metodo_entrega ON ordenes(metodo_entrega);
CREATE INDEX IF NOT EXISTS idx_ordenes_calificacion ON ordenes(calificacion) WHERE calificacion IS NOT NULL;

\echo '✅ Tabla ORDENES actualizada'

-- ==================== TABLA ORDEN_DETALLES ====================
\echo '📋 Actualizando tabla ORDEN_DETALLES...'

ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS destino_preparacion VARCHAR(20);
ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS preparado BOOLEAN DEFAULT false;
ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS hora_preparacion TIMESTAMP;
ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS modificadores TEXT; -- JSON de modificadores
ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS descuento_item DECIMAL(10,2) DEFAULT 0;

-- Índices para orden_detalles
CREATE INDEX IF NOT EXISTS idx_orden_detalles_destino ON orden_detalles(destino_preparacion) WHERE preparado = false;
CREATE INDEX IF NOT EXISTS idx_orden_detalles_preparado ON orden_detalles(preparado) WHERE preparado = false;

\echo '✅ Tabla ORDEN_DETALLES actualizada'

-- ==================== TABLA MESAS ====================
\echo '📋 Actualizando tabla MESAS...'

ALTER TABLE mesas ADD COLUMN IF NOT EXISTS descripcion TEXT;
ALTER TABLE mesas ADD COLUMN IF NOT EXISTS forma VARCHAR(20); -- CIRCULAR, CUADRADA, RECTANGULAR
ALTER TABLE mesas ADD COLUMN IF NOT EXISTS fumadores BOOLEAN DEFAULT false;
ALTER TABLE mesas ADD COLUMN IF NOT EXISTS vista_especial VARCHAR(50);
ALTER TABLE mesas ADD COLUMN IF NOT EXISTS accesibilidad BOOLEAN DEFAULT false;

\echo '✅ Tabla MESAS actualizada'

-- ==================== TABLA PAGOS ====================
\echo '📋 Actualizando tabla PAGOS...'

ALTER TABLE pagos ADD COLUMN IF NOT EXISTS estado_pago VARCHAR(20) DEFAULT 'COMPLETADO';
ALTER TABLE pagos ADD COLUMN IF NOT EXISTS comprobante_url VARCHAR(255);
ALTER TABLE pagos ADD COLUMN IF NOT EXISTS ip_address VARCHAR(45);
ALTER TABLE pagos ADD COLUMN IF NOT EXISTS dispositivo VARCHAR(100);

\echo '✅ Tabla PAGOS actualizada'

-- ==================== VERIFICACIÓN FINAL ====================
\echo ''
\echo 'Verificando estructura de tablas...'
\echo ''

-- Verificar MEMBRESIAS
SELECT COUNT(*) as membresias_ok FROM information_schema.columns 
WHERE table_name = 'membresias' AND column_name IN ('numero_membresia', 'fecha_nacimiento', 'dui_pasaporte');

-- Verificar PRODUCTOS  
SELECT COUNT(*) as productos_ok FROM information_schema.columns 
WHERE table_name = 'productos' AND column_name IN ('codigo_interno', 'marca', 'proveedor');

-- Verificar ORDEN_DETALLES
SELECT COUNT(*) as orden_detalles_ok FROM information_schema.columns 
WHERE table_name = 'orden_detalles' AND column_name IN ('destino_preparacion', 'preparado');

COMMIT;

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   ✅ SINCRONIZACIÓN COMPLETADA EXITOSAMENTE'
\echo '═══════════════════════════════════════════════════════════'
\echo ''
\echo 'Todas las columnas han sido agregadas y sincronizadas.'
\echo ''
