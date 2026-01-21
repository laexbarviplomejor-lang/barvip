-- ================================================
-- DATOS DE PRUEBA PARA TERMINAL 1
-- Ejecutar SOLO si no tienes productos de prueba
-- ================================================

-- Verificar si existen categorías
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM categorias WHERE id = 1) THEN
        INSERT INTO categorias (id, nombre, descripcion, activa) 
        VALUES (1, 'Bebidas', 'Bebidas y refrescos', true);
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM categorias WHERE id = 2) THEN
        INSERT INTO categorias (id, nombre, descripcion, activa) 
        VALUES (2, 'Comida', 'Comida y snacks', true);
    END IF;
END $$;

-- Insertar productos de prueba SI NO EXISTEN
INSERT INTO productos (nombre, codigo_barras, precio_venta, precio_compra, stock_actual, stock_minimo, categoria_id, activo)
SELECT * FROM (VALUES
    ('Coca Cola 2L', '7501055309085', 2.50, 1.50, 100, 10, 1, true),
    ('Cerveza Pilsener', '7501234567890', 1.50, 0.90, 200, 20, 1, true),
    ('Pepsi 2L', '7501055310791', 2.25, 1.40, 80, 10, 1, true),
    ('Agua Cristal', '7501234000001', 0.75, 0.40, 300, 50, 1, true),
    ('Nachos con Queso', '7501098765432', 3.50, 2.00, 50, 10, 2, true),
    ('Alitas BBQ', '7501098765433', 5.00, 3.00, 40, 10, 2, true),
    ('Hamburguesa Clásica', '7501098765434', 4.50, 2.50, 30, 5, 2, true),
    ('Papas Fritas', '7501098765435', 2.00, 1.00, 60, 15, 2, true),
    ('Café Americano', '7501098765436', 1.50, 0.50, 200, 30, 1, true),
    ('Té Helado', '7501098765437', 1.75, 0.75, 150, 20, 1, true)
) AS v(nombre, codigo_barras, precio_venta, precio_compra, stock_actual, stock_minimo, categoria_id, activo)
WHERE NOT EXISTS (
    SELECT 1 FROM productos WHERE codigo_barras = v.codigo_barras
);

-- Mostrar productos insertados
SELECT id, nombre, codigo_barras, precio_venta, stock_actual 
FROM productos 
ORDER BY id 
LIMIT 10;

ECHO.
ECHO ========================================
ECHO   PRODUCTOS DE PRUEBA VERIFICADOS
ECHO ========================================
ECHO.
ECHO Si ves productos arriba, está listo.
ECHO Si no, ejecuta este script en PostgreSQL.
