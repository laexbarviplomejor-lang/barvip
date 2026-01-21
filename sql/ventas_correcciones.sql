-- =====================================================
-- CORRECCIONES PARA ERRORES DE MIGRACIÓN
-- =====================================================

-- 1. Agregar columna terminal_codigo si no existe
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name='inventario_movimientos' 
        AND column_name='terminal_codigo'
    ) THEN
        ALTER TABLE inventario_movimientos 
        ADD COLUMN terminal_codigo VARCHAR(10);
        RAISE NOTICE 'Columna terminal_codigo agregada';
    ELSE
        RAISE NOTICE 'Columna terminal_codigo ya existe';
    END IF;
END $$;

-- 2. Agregar columna fecha_hora si no existe
DO $$ 
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name='inventario_movimientos' 
        AND column_name='fecha_hora'
    ) THEN
        ALTER TABLE inventario_movimientos 
        ADD COLUMN fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
        RAISE NOTICE 'Columna fecha_hora agregada';
    ELSE
        RAISE NOTICE 'Columna fecha_hora ya existe';
    END IF;
END $$;

-- 3. Agregar foreign key si no existe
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
        RAISE NOTICE 'Foreign key agregada';
    ELSE
        RAISE NOTICE 'Foreign key ya existe';
    END IF;
END $$;

-- 4. Crear índices si no existen
CREATE INDEX IF NOT EXISTS idx_inventario_producto ON inventario_movimientos(producto_id, fecha_hora);
CREATE INDEX IF NOT EXISTS idx_inventario_terminal ON inventario_movimientos(terminal_codigo, fecha_hora);

-- 5. Verificar estructura de tabla productos
DO $$ 
BEGIN
    -- Agregar columna precio si no existe
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name='productos' 
        AND column_name='precio'
    ) THEN
        RAISE NOTICE 'ADVERTENCIA: Tabla productos no tiene columna precio';
    END IF;
END $$;

-- 6. Verificar estructura de tabla mesas
DO $$ 
BEGIN
    -- Agregar columna numero si no existe
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name='mesas' 
        AND column_name='numero'
    ) THEN
        RAISE NOTICE 'ADVERTENCIA: Tabla mesas no tiene columna numero';
    END IF;
END $$;

-- 7. Recrear vistas sin columnas problemáticas
DROP VIEW IF EXISTS productos_por_destino CASCADE;
CREATE OR REPLACE VIEW productos_por_destino AS
SELECT 
    p.id,
    p.nombre,
    p.es_alcoholico,
    p.destino_preparacion,
    d.nombre as nombre_destino,
    c.nombre as categoria
FROM productos p
LEFT JOIN destinos_preparacion d ON p.destino_preparacion = d.codigo
LEFT JOIN categorias c ON p.categoria_id = c.id
WHERE p.activo = true;

DROP VIEW IF EXISTS consumo_alcohol_por_mesa CASCADE;
CREATE OR REPLACE VIEW consumo_alcohol_por_mesa AS
SELECT 
    l.mesa_id,
    l.terminal_codigo,
    COUNT(DISTINCT l.producto_id) as productos_diferentes,
    SUM(l.cantidad) as total_bebidas,
    l.fecha_hora::date as fecha
FROM limite_alcohol_tracking l
WHERE DATE(l.fecha_hora) = CURRENT_DATE
GROUP BY l.mesa_id, l.terminal_codigo, l.fecha_hora::date;

-- Verificación final
SELECT 'Correcciones aplicadas correctamente' as mensaje;

-- Mostrar estructura de inventario_movimientos
SELECT 
    column_name, 
    data_type, 
    is_nullable
FROM information_schema.columns
WHERE table_name = 'inventario_movimientos'
ORDER BY ordinal_position;
