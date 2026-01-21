-- =====================================================
-- SISTEMA BARVIP - MÓDULO VENTAS MULTITERMINAL
-- Arquitectura Completa Limpia
-- Fecha: 2026-01-10
-- =====================================================

-- =====================================================
-- 1. CONFIGURACIÓN DE TERMINALES
-- =====================================================
CREATE TABLE IF NOT EXISTS terminal_config (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(10) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    ubicacion VARCHAR(100),
    permite_alcohol BOOLEAN DEFAULT false,
    limite_alcohol_por_cliente INTEGER,
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Datos iniciales de terminales
INSERT INTO terminal_config (codigo, nombre, ubicacion, permite_alcohol, limite_alcohol_por_cliente) 
VALUES
    ('T1', 'Restaurante', 'Nivel Superior', false, NULL),
    ('T2', 'Bar', 'Nivel Bajo', true, NULL),
    ('T3', 'Cafetería', 'Nivel Superior', true, 2)
ON CONFLICT (codigo) DO NOTHING;

-- =====================================================
-- 2. DESTINOS DE PREPARACIÓN
-- =====================================================
CREATE TABLE IF NOT EXISTS destinos_preparacion (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(20) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    impresora_nombre VARCHAR(255),
    orden_impresion INTEGER DEFAULT 1,
    activo BOOLEAN DEFAULT true
);

-- Datos iniciales de destinos
INSERT INTO destinos_preparacion (codigo, nombre, impresora_nombre, orden_impresion) 
VALUES
    ('COCINA', 'Cocina Principal', 'Impresora_Cocina', 1),
    ('COCINA_BAR', 'Cocina de Bar', 'Impresora_Bar_Cocina', 2),
    ('CAFETERIA', 'Cafetería', 'Impresora_Cafeteria', 3)
ON CONFLICT (codigo) DO NOTHING;

-- =====================================================
-- 3. ACTUALIZAR TABLA PRODUCTOS
-- =====================================================
ALTER TABLE productos 
ADD COLUMN IF NOT EXISTS destino_preparacion VARCHAR(20),
ADD COLUMN IF NOT EXISTS es_alcoholico BOOLEAN DEFAULT false,
ADD COLUMN IF NOT EXISTS codigo_barras VARCHAR(100),
ADD COLUMN IF NOT EXISTS categoria_tipo VARCHAR(50),
ADD COLUMN IF NOT EXISTS tiempo_preparacion_minutos INTEGER DEFAULT 10;

-- Agregar foreign key si no existe
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_productos_destino'
    ) THEN
        ALTER TABLE productos 
        ADD CONSTRAINT fk_productos_destino 
        FOREIGN KEY (destino_preparacion) 
        REFERENCES destinos_preparacion(codigo);
    END IF;
END $$;

-- =====================================================
-- 4. TRACKING DE LÍMITES DE ALCOHOL
-- =====================================================
CREATE TABLE IF NOT EXISTS limite_alcohol_tracking (
    id SERIAL PRIMARY KEY,
    orden_id INTEGER REFERENCES ordenes(id) ON DELETE CASCADE,
    mesa_id INTEGER REFERENCES mesas(id),
    cliente_nombre VARCHAR(255),
    producto_id INTEGER REFERENCES productos(id),
    cantidad INTEGER NOT NULL,
    terminal_codigo VARCHAR(10),
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    usuario_registro INTEGER REFERENCES usuarios(id)
);

-- Agregar foreign key a terminal_config
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_limite_terminal'
    ) THEN
        ALTER TABLE limite_alcohol_tracking 
        ADD CONSTRAINT fk_limite_terminal 
        FOREIGN KEY (terminal_codigo) 
        REFERENCES terminal_config(codigo);
    END IF;
END $$;

-- Índices para consultas rápidas
CREATE INDEX IF NOT EXISTS idx_limite_alcohol_mesa ON limite_alcohol_tracking(mesa_id, fecha_hora);
CREATE INDEX IF NOT EXISTS idx_limite_alcohol_orden ON limite_alcohol_tracking(orden_id);

-- =====================================================
-- 5. ETIQUETAS DE PRODUCTOS
-- =====================================================
CREATE TABLE IF NOT EXISTS etiquetas_productos (
    id SERIAL PRIMARY KEY,
    producto_id INTEGER REFERENCES productos(id) ON DELETE CASCADE,
    codigo_barras VARCHAR(100) UNIQUE,
    qr_code TEXT,
    tipo_etiqueta VARCHAR(50),
    fecha_generacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generada_por INTEGER REFERENCES usuarios(id),
    activo BOOLEAN DEFAULT true
);

-- =====================================================
-- 6. HISTORIAL DE INVENTARIO CENTRALIZADO
-- =====================================================
CREATE TABLE IF NOT EXISTS inventario_movimientos (
    id SERIAL PRIMARY KEY,
    producto_id INTEGER REFERENCES productos(id),
    tipo_movimiento VARCHAR(20) NOT NULL,
    cantidad INTEGER NOT NULL,
    stock_anterior INTEGER,
    stock_nuevo INTEGER,
    terminal_codigo VARCHAR(10),
    orden_id INTEGER REFERENCES ordenes(id),
    usuario_id INTEGER REFERENCES usuarios(id),
    observaciones TEXT,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Agregar foreign key a terminal_config
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_inventario_terminal'
    ) THEN
        ALTER TABLE inventario_movimientos 
        ADD CONSTRAINT fk_inventario_terminal 
        FOREIGN KEY (terminal_codigo) 
        REFERENCES terminal_config(codigo);
    END IF;
END $$;

-- Índices para reportes
CREATE INDEX IF NOT EXISTS idx_inventario_producto ON inventario_movimientos(producto_id, fecha_hora);
CREATE INDEX IF NOT EXISTS idx_inventario_terminal ON inventario_movimientos(terminal_codigo, fecha_hora);

-- =====================================================
-- 7. CONFIGURACIÓN DE IMPRESORAS
-- =====================================================
CREATE TABLE IF NOT EXISTS impresoras_config (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(255) UNIQUE NOT NULL,
    tipo VARCHAR(50),
    ruta_sistema VARCHAR(500),
    destino_preparacion_codigo VARCHAR(20),
    activa BOOLEAN DEFAULT true,
    configuracion_json TEXT
);

-- Agregar foreign key
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_impresora_destino'
    ) THEN
        ALTER TABLE impresoras_config 
        ADD CONSTRAINT fk_impresora_destino 
        FOREIGN KEY (destino_preparacion_codigo) 
        REFERENCES destinos_preparacion(codigo);
    END IF;
END $$;

-- Datos iniciales de impresoras
INSERT INTO impresoras_config (nombre, tipo, destino_preparacion_codigo, activa) 
VALUES
    ('Impresora_Cocina', 'COCINA', 'COCINA', true),
    ('Impresora_Bar_Cocina', 'COCINA', 'COCINA_BAR', true),
    ('Impresora_Cafeteria', 'COCINA', 'CAFETERIA', true)
ON CONFLICT (nombre) DO NOTHING;

-- =====================================================
-- 8. ACTUALIZAR TABLA ORDEN_DETALLES
-- =====================================================
ALTER TABLE orden_detalles
ADD COLUMN IF NOT EXISTS estado_preparacion VARCHAR(30) DEFAULT 'PENDIENTE',
ADD COLUMN IF NOT EXISTS tiempo_inicio_preparacion TIMESTAMP,
ADD COLUMN IF NOT EXISTS tiempo_fin_preparacion TIMESTAMP,
ADD COLUMN IF NOT EXISTS preparado_por INTEGER REFERENCES usuarios(id);

-- =====================================================
-- 9. VISTAS ÚTILES
-- =====================================================

-- Vista de productos por destino
CREATE OR REPLACE VIEW productos_por_destino AS
SELECT 
    p.id,
    p.nombre,
    p.precio,
    p.es_alcoholico,
    p.destino_preparacion,
    d.nombre as nombre_destino,
    c.nombre as categoria
FROM productos p
LEFT JOIN destinos_preparacion d ON p.destino_preparacion = d.codigo
LEFT JOIN categorias c ON p.categoria_id = c.id
WHERE p.activo = true;

-- Vista de consumo de alcohol por mesa
CREATE OR REPLACE VIEW consumo_alcohol_por_mesa AS
SELECT 
    l.mesa_id,
    m.numero as numero_mesa,
    l.terminal_codigo,
    COUNT(DISTINCT l.producto_id) as productos_diferentes,
    SUM(l.cantidad) as total_bebidas,
    l.fecha_hora::date as fecha
FROM limite_alcohol_tracking l
JOIN mesas m ON l.mesa_id = m.id
WHERE DATE(l.fecha_hora) = CURRENT_DATE
GROUP BY l.mesa_id, m.numero, l.terminal_codigo, l.fecha_hora::date;

-- =====================================================
-- 10. FUNCIÓN PARA VALIDAR LÍMITE DE ALCOHOL
-- =====================================================
CREATE OR REPLACE FUNCTION validar_limite_alcohol(
    p_terminal_codigo VARCHAR,
    p_mesa_id INTEGER,
    p_cantidad_nueva INTEGER
) RETURNS BOOLEAN AS $$
DECLARE
    v_limite INTEGER;
    v_consumido INTEGER;
BEGIN
    -- Obtener el límite del terminal
    SELECT limite_alcohol_por_cliente INTO v_limite
    FROM terminal_config
    WHERE codigo = p_terminal_codigo AND permite_alcohol = true;
    
    -- Si no hay límite (NULL), permitir
    IF v_limite IS NULL THEN
        RETURN true;
    END IF;
    
    -- Calcular lo ya consumido hoy en esta mesa
    SELECT COALESCE(SUM(cantidad), 0) INTO v_consumido
    FROM limite_alcohol_tracking
    WHERE mesa_id = p_mesa_id
    AND terminal_codigo = p_terminal_codigo
    AND DATE(fecha_hora) = CURRENT_DATE;
    
    -- Validar si excede el límite
    RETURN (v_consumido + p_cantidad_nueva) <= v_limite;
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- VERIFICACIÓN FINAL
-- =====================================================
SELECT 'Base de datos actualizada correctamente' as mensaje;
SELECT 'Terminales configurados: ' || COUNT(*) as terminales FROM terminal_config;
SELECT 'Destinos configurados: ' || COUNT(*) as destinos FROM destinos_preparacion;
SELECT 'Impresoras configuradas: ' || COUNT(*) as impresoras FROM impresoras_config;
