-- =====================================================
-- SCRIPT SQL COMPLETO PARA MÓDULO DE VENTAS - BARVIP
-- Crea/Actualiza tablas: ordenes, orden_detalles, pagos
-- Compatible con PostgreSQL 12+
-- =====================================================

-- Guardar como: C:\BARVIP\sql\crear_tablas_ventas.sql

\c barvip;

-- =====================================================
-- 1. TABLA: ordenes
-- =====================================================
CREATE TABLE IF NOT EXISTS ordenes (
    id BIGSERIAL PRIMARY KEY,
    numero_orden VARCHAR(50) UNIQUE NOT NULL,
    mesa_id BIGINT REFERENCES mesas(id),
    usuario_id BIGINT REFERENCES usuarios(id),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    
    -- Montos
    subtotal DECIMAL(10,2) DEFAULT 0.00,
    iva DECIMAL(10,2) DEFAULT 0.00,
    descuento DECIMAL(10,2) DEFAULT 0.00,
    propina DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_pagado DECIMAL(10,2) DEFAULT 0.00,
    
    -- Información adicional
    metodo_pago VARCHAR(50),
    notas TEXT,
    
    -- Timestamps
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    fecha_cierre TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_estado CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'COMPLETADA', 'CANCELADA', 'PAGADA', 'ABIERTA')),
    CONSTRAINT chk_totales CHECK (total >= 0 AND subtotal >= 0)
);

-- Índices para optimizar consultas
CREATE INDEX IF NOT EXISTS idx_ordenes_estado ON ordenes(estado);
CREATE INDEX IF NOT EXISTS idx_ordenes_mesa ON ordenes(mesa_id);
CREATE INDEX IF NOT EXISTS idx_ordenes_usuario ON ordenes(usuario_id);
CREATE INDEX IF NOT EXISTS idx_ordenes_fecha ON ordenes(fecha_creacion);
CREATE INDEX IF NOT EXISTS idx_ordenes_numero ON ordenes(numero_orden);

-- =====================================================
-- 2. TABLA: orden_detalles
-- =====================================================
CREATE TABLE IF NOT EXISTS orden_detalles (
    id BIGSERIAL PRIMARY KEY,
    orden_id BIGINT NOT NULL REFERENCES ordenes(id) ON DELETE CASCADE,
    producto_id BIGINT NOT NULL REFERENCES productos(id),
    
    -- Cantidad y precios
    cantidad INTEGER NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    
    -- Preparación
    destino_preparacion VARCHAR(20) DEFAULT 'COCINA',
    preparado BOOLEAN DEFAULT FALSE,
    
    -- Notas
    notas_especiales TEXT,
    
    -- Constraints
    CONSTRAINT chk_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_precios CHECK (precio_unitario >= 0 AND subtotal >= 0),
    CONSTRAINT chk_destino CHECK (destino_preparacion IN ('COCINA', 'BAR', 'CAFETERIA', 'DIRECTO'))
);

-- Índices
CREATE INDEX IF NOT EXISTS idx_detalles_orden ON orden_detalles(orden_id);
CREATE INDEX IF NOT EXISTS idx_detalles_producto ON orden_detalles(producto_id);
CREATE INDEX IF NOT EXISTS idx_detalles_preparacion ON orden_detalles(destino_preparacion, preparado);

-- =====================================================
-- 3. TABLA: pagos
-- =====================================================
CREATE TABLE IF NOT EXISTS pagos (
    id BIGSERIAL PRIMARY KEY,
    orden_id BIGINT NOT NULL REFERENCES ordenes(id) ON DELETE CASCADE,
    
    -- Información del pago
    metodo_pago VARCHAR(50) NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    referencia VARCHAR(100),
    confirmado BOOLEAN DEFAULT TRUE,
    
    -- Timestamp
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_monto CHECK (monto > 0),
    CONSTRAINT chk_metodo CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'MIXTO', 'CREDITO'))
);

-- Índices
CREATE INDEX IF NOT EXISTS idx_pagos_orden ON pagos(orden_id);
CREATE INDEX IF NOT EXISTS idx_pagos_fecha ON pagos(fecha_creacion);
CREATE INDEX IF NOT EXISTS idx_pagos_metodo ON pagos(metodo_pago);

-- =====================================================
-- 4. FUNCIÓN: Generar número de orden automático
-- =====================================================
CREATE OR REPLACE FUNCTION generar_numero_orden()
RETURNS TEXT AS $$
DECLARE
    prefijo TEXT;
    contador INTEGER;
    numero_generado TEXT;
BEGIN
    -- Prefijo con fecha actual: ORD-YYYYMMDD
    prefijo := 'ORD-' || TO_CHAR(CURRENT_DATE, 'YYYYMMDD');
    
    -- Obtener el último número del día
    SELECT COALESCE(MAX(CAST(SUBSTRING(numero_orden FROM 15) AS INTEGER)), 0) + 1
    INTO contador
    FROM ordenes
    WHERE numero_orden LIKE prefijo || '%';
    
    -- Generar número completo: ORD-20260110-0001
    numero_generado := prefijo || '-' || LPAD(contador::TEXT, 4, '0');
    
    RETURN numero_generado;
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- 5. TRIGGER: Actualizar totales automáticamente
-- =====================================================
CREATE OR REPLACE FUNCTION actualizar_total_orden()
RETURNS TRIGGER AS $$
BEGIN
    -- Recalcular total de la orden basado en sus detalles
    UPDATE ordenes SET
        subtotal = (
            SELECT COALESCE(SUM(subtotal), 0)
            FROM orden_detalles
            WHERE orden_id = NEW.orden_id
        ),
        fecha_actualizacion = CURRENT_TIMESTAMP
    WHERE id = NEW.orden_id;
    
    -- Recalcular IVA y total
    UPDATE ordenes SET
        iva = subtotal * 0.13,
        total = subtotal + (subtotal * 0.13) - COALESCE(descuento, 0)
    WHERE id = NEW.orden_id;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Crear trigger
DROP TRIGGER IF EXISTS trg_actualizar_total_orden ON orden_detalles;
CREATE TRIGGER trg_actualizar_total_orden
    AFTER INSERT OR UPDATE OR DELETE ON orden_detalles
    FOR EACH ROW
    EXECUTE FUNCTION actualizar_total_orden();

-- =====================================================
-- 6. VISTA: Resumen de órdenes con información completa
-- =====================================================
CREATE OR REPLACE VIEW v_ordenes_completas AS
SELECT 
    o.id,
    o.numero_orden,
    o.estado,
    m.numero_mesa,
    m.ubicacion as ubicacion_mesa,
    u.nombre as nombre_usuario,
    o.subtotal,
    o.iva,
    o.descuento,
    o.propina,
    o.total,
    o.total_pagado,
    o.metodo_pago,
    o.notas,
    o.fecha_creacion,
    o.fecha_cierre,
    (SELECT COUNT(*) FROM orden_detalles WHERE orden_id = o.id) as total_items,
    (SELECT COUNT(*) FROM orden_detalles WHERE orden_id = o.id AND preparado = true) as items_preparados,
    CASE 
        WHEN (SELECT COUNT(*) FROM orden_detalles WHERE orden_id = o.id) = 
             (SELECT COUNT(*) FROM orden_detalles WHERE orden_id = o.id AND preparado = true)
        THEN true
        ELSE false
    END as todo_preparado
FROM ordenes o
LEFT JOIN mesas m ON o.mesa_id = m.id
LEFT JOIN usuarios u ON o.usuario_id = u.id;

-- =====================================================
-- 7. DATOS DE PRUEBA (OPCIONAL - Comentar en producción)
-- =====================================================

-- Insertar orden de prueba
-- INSERT INTO ordenes (numero_orden, mesa_id, usuario_id, estado, subtotal, iva, total)
-- VALUES ('ORD-20260110-0001', 1, 1, 'PENDIENTE', 25.00, 3.25, 28.25);

-- Insertar detalles de prueba
-- INSERT INTO orden_detalles (orden_id, producto_id, cantidad, precio_unitario, subtotal, destino_preparacion)
-- SELECT 
--     (SELECT id FROM ordenes WHERE numero_orden = 'ORD-20260110-0001'),
--     id,
--     2,
--     precio_venta,
--     precio_venta * 2,
--     'COCINA'
-- FROM productos WHERE codigo_barras = 'TEST001';

-- =====================================================
-- 8. VERIFICACIÓN DE ESTRUCTURA
-- =====================================================

-- Ver estructura de tablas
SELECT 
    table_name,
    column_name,
    data_type,
    is_nullable
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN ('ordenes', 'orden_detalles', 'pagos')
ORDER BY table_name, ordinal_position;

-- Contar registros
SELECT 
    'ordenes' as tabla,
    COUNT(*) as registros
FROM ordenes
UNION ALL
SELECT 
    'orden_detalles',
    COUNT(*)
FROM orden_detalles
UNION ALL
SELECT 
    'pagos',
    COUNT(*)
FROM pagos;

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================

-- Para ejecutar este script:
-- psql -U postgres -d barvip -f C:\BARVIP\sql\crear_tablas_ventas.sql

COMMIT;