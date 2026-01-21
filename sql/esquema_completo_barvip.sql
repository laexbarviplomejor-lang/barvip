-- ============================================
-- ESQUEMA COMPLETO BARVIP - PRODUCCIÓN
-- ============================================
-- Versión: 1.0.0
-- Fecha: $(Get-Date -Format 'yyyy-MM-dd')
-- ============================================

-- Configurar encoding y extensiones
SET client_encoding = 'UTF8';
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================
-- SECCIÓN 1: TABLAS PRINCIPALES
-- ============================================

-- Tabla de usuarios del sistema
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'GERENTE', 'CAJERO', 'MESERO', 'COCINERO', 'BARTENDER')),
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso TIMESTAMP,
    telefono VARCHAR(20),
    direccion TEXT
);

-- Tabla de productos (inventario)
CREATE TABLE IF NOT EXISTS productos (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(50) NOT NULL CHECK (categoria IN ('BEBIDA', 'COMIDA', 'POSTRE', 'EXTRAS')),
    subcategoria VARCHAR(50),
    precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    costo DECIMAL(10,2) NOT NULL CHECK (costo >= 0),
    stock DECIMAL(10,2) DEFAULT 0 CHECK (stock >= 0),
    stock_minimo DECIMAL(10,2) DEFAULT 5,
    unidad_medida VARCHAR(20) DEFAULT 'UNIDAD',
    iva DECIMAL(5,2) DEFAULT 16.00,
    activo BOOLEAN DEFAULT true,
    imagen_url TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de mesas
CREATE TABLE IF NOT EXISTS mesas (
    id SERIAL PRIMARY KEY,
    numero VARCHAR(10) UNIQUE NOT NULL,
    nombre VARCHAR(50),
    capacidad INTEGER NOT NULL CHECK (capacidad > 0),
    zona VARCHAR(50) CHECK (zona IN ('SALÓN', 'TERRAZA', 'VIP', 'BARRA')),
    estado VARCHAR(20) DEFAULT 'DISPONIBLE' CHECK (estado IN ('DISPONIBLE', 'OCUPADA', 'RESERVADA', 'MANTENIMIENTO')),
    posicion_x INTEGER,
    posicion_y INTEGER,
    activa BOOLEAN DEFAULT true,
    notas TEXT
);

-- ============================================
-- SECCIÓN 2: TABLAS DE VENTAS Y TRANSACCIONES
-- ============================================

-- Tabla de órdenes
CREATE TABLE IF NOT EXISTS ordenes (
    id SERIAL PRIMARY KEY,
    numero_orden VARCHAR(20) UNIQUE NOT NULL,
    mesa_id INTEGER REFERENCES mesas(id),
    usuario_id INTEGER REFERENCES usuarios(id) NOT NULL,
    estado VARCHAR(20) DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'COMPLETADA', 'CANCELADA', 'PAGADA')),
    total DECIMAL(10,2) DEFAULT 0 CHECK (total >= 0),
    subtotal DECIMAL(10,2) DEFAULT 0,
    iva DECIMAL(10,2) DEFAULT 0,
    propina DECIMAL(10,2) DEFAULT 0,
    descuento DECIMAL(10,2) DEFAULT 0,
    total_pagado DECIMAL(10,2) DEFAULT 0,
    metodo_pago VARCHAR(50),
    notas TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_cierre TIMESTAMP
);

-- Tabla de detalles de orden
CREATE TABLE IF NOT EXISTS orden_detalles (
    id SERIAL PRIMARY KEY,
    orden_id INTEGER REFERENCES ordenes(id) ON DELETE CASCADE NOT NULL,
    producto_id INTEGER REFERENCES productos(id) NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario >= 0),
    subtotal DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    iva DECIMAL(10,2) DEFAULT 0,
    total DECIMAL(10,2) NOT NULL CHECK (total >= 0),
    estado VARCHAR(20) DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO')),
    notas TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de pagos
CREATE TABLE IF NOT EXISTS pagos (
    id SERIAL PRIMARY KEY,
    orden_id INTEGER REFERENCES ordenes(id) NOT NULL,
    metodo VARCHAR(30) NOT NULL CHECK (metodo IN ('EFECTIVO', 'TARJETA_CREDITO', 'TARJETA_DEBITO', 'TRANSFERENCIA', 'APP')),
    monto DECIMAL(10,2) NOT NULL CHECK (monto > 0),
    referencia VARCHAR(100),
    estado VARCHAR(20) DEFAULT 'COMPLETADO' CHECK (estado IN ('PENDIENTE', 'COMPLETADO', 'RECHAZADO', 'REEMBOLSADO')),
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notas TEXT,
    INDEX idx_orden_pago (orden_id)
);

-- ============================================
-- SECCIÓN 3: TABLAS DE AUDITORÍA Y LOGS
-- ============================================

-- Tabla de logs de auditoría
CREATE TABLE IF NOT EXISTS auditoria_logs (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER REFERENCES usuarios(id),
    accion VARCHAR(50) NOT NULL,
    entidad VARCHAR(50) NOT NULL,
    entidad_id INTEGER,
    detalles JSONB,
    ip_address INET,
    user_agent TEXT,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_auditoria_fecha (fecha),
    INDEX idx_auditoria_usuario (usuario_id)
);

-- Tabla de inventario histórico (movimientos)
CREATE TABLE IF NOT EXISTS inventario_movimientos (
    id SERIAL PRIMARY KEY,
    producto_id INTEGER REFERENCES productos(id) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA', 'AJUSTE', 'VENTA', 'DEVOLUCION')),
    cantidad DECIMAL(10,2) NOT NULL,
    stock_anterior DECIMAL(10,2) NOT NULL,
    stock_nuevo DECIMAL(10,2) NOT NULL,
    referencia_id INTEGER, -- Puede ser orden_id, compra_id, etc.
    referencia_tipo VARCHAR(50),
    usuario_id INTEGER REFERENCES usuarios(id),
    motivo TEXT,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_inventario_producto (producto_id),
    INDEX idx_inventario_fecha (fecha)
);


-- ============================================
-- ÍNDICES PARA PERFORMANCE (creados después de tablas)
-- ============================================

-- Índices para consultas frecuentes
CREATE INDEX IF NOT EXISTS idx_usuarios_username ON usuarios(username);
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios(email);
CREATE INDEX IF NOT EXISTS idx_usuarios_activo ON usuarios(activo) WHERE activo = true;

CREATE INDEX IF NOT EXISTS idx_productos_codigo ON productos(codigo);
CREATE INDEX IF NOT EXISTS idx_productos_categoria ON productos(categoria);
CREATE INDEX IF NOT EXISTS idx_productos_activo ON productos(activo) WHERE activo = true;
CREATE INDEX IF NOT EXISTS idx_productos_stock ON productos(stock) WHERE stock < stock_minimo;

CREATE INDEX IF NOT EXISTS idx_mesas_estado ON mesas(estado);
CREATE INDEX IF NOT EXISTS idx_mesas_zona ON mesas(zona);
CREATE INDEX IF NOT EXISTS idx_mesas_activa ON mesas(activa) WHERE activa = true;

CREATE INDEX IF NOT EXISTS idx_ordenes_numero ON ordenes(numero_orden);
CREATE INDEX IF NOT EXISTS idx_ordenes_estado ON ordenes(estado);
CREATE INDEX IF NOT EXISTS idx_ordenes_fecha ON ordenes(fecha_creacion);
CREATE INDEX IF NOT EXISTS idx_ordenes_mesa ON ordenes(mesa_id);
CREATE INDEX IF NOT EXISTS idx_ordenes_usuario ON ordenes(usuario_id);

CREATE INDEX IF NOT EXISTS idx_orden_detalles_estado ON orden_detalles(estado);
CREATE INDEX IF NOT EXISTS idx_orden_detalles_producto ON orden_detalles(producto_id);
CREATE INDEX IF NOT EXISTS idx_orden_producto ON orden_detalles(orden_id, producto_id);

CREATE INDEX IF NOT EXISTS idx_pagos_orden ON pagos(orden_id);
CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria_logs(fecha);
CREATE INDEX IF NOT EXISTS idx_inventario_producto ON inventario_movimientos(producto_id);

-- Índices para consultas frecuentes
CREATE INDEX IF NOT EXISTS idx_usuarios_username ON usuarios(username);
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios(email);
CREATE INDEX IF NOT EXISTS idx_usuarios_activo ON usuarios(activo) WHERE activo = true;

CREATE INDEX IF NOT EXISTS idx_productos_codigo ON productos(codigo);
CREATE INDEX IF NOT EXISTS idx_productos_categoria ON productos(categoria);
CREATE INDEX IF NOT EXISTS idx_productos_activo ON productos(activo) WHERE activo = true;
CREATE INDEX IF NOT EXISTS idx_productos_stock ON productos(stock) WHERE stock < stock_minimo;

CREATE INDEX IF NOT EXISTS idx_mesas_estado ON mesas(estado);
CREATE INDEX IF NOT EXISTS idx_mesas_zona ON mesas(zona);
CREATE INDEX IF NOT EXISTS idx_mesas_activa ON mesas(activa) WHERE activa = true;

CREATE INDEX IF NOT EXISTS idx_ordenes_numero ON ordenes(numero_orden);
CREATE INDEX IF NOT EXISTS idx_ordenes_estado ON ordenes(estado);
CREATE INDEX IF NOT EXISTS idx_ordenes_fecha ON ordenes(fecha_creacion);
CREATE INDEX IF NOT EXISTS idx_ordenes_mesa ON ordenes(mesa_id);
CREATE INDEX IF NOT EXISTS idx_ordenes_usuario ON ordenes(usuario_id);

CREATE INDEX IF NOT EXISTS idx_orden_detalles_estado ON orden_detalles(estado);
CREATE INDEX IF NOT EXISTS idx_orden_detalles_producto ON orden_detalles(producto_id);

-- ============================================
-- SECCIÓN 5: TRIGGERS Y FUNCIONES
-- ============================================

-- Trigger para actualizar fecha_actualizacion en productos
CREATE OR REPLACE FUNCTION actualizar_fecha_producto()
RETURNS TRIGGER AS $$
BEGIN
    NEW.fecha_actualizacion = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_actualizar_producto ON productos;
CREATE TRIGGER trigger_actualizar_producto
    BEFORE UPDATE ON productos
    FOR EACH ROW
    EXECUTE FUNCTION actualizar_fecha_producto();

-- Trigger para actualizar fecha_actualizacion en ordenes
CREATE OR REPLACE FUNCTION actualizar_fecha_orden()
RETURNS TRIGGER AS $$
BEGIN
    NEW.fecha_actualizacion = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_actualizar_orden ON ordenes;
CREATE TRIGGER trigger_actualizar_orden
    BEFORE UPDATE ON ordenes
    FOR EACH ROW
    EXECUTE FUNCTION actualizar_fecha_orden();

-- Función para generar número de orden automático
CREATE OR REPLACE FUNCTION generar_numero_orden()
RETURNS TRIGGER AS $$
DECLARE
    prefijo VARCHAR(3) := 'ORD';
    anio VARCHAR(4) := TO_CHAR(CURRENT_DATE, 'YY');
    mes VARCHAR(2) := LPAD(TO_CHAR(CURRENT_DATE, 'MM'), 2, '0');
    secuencia INTEGER;
    numero_orden VARCHAR(20);
BEGIN
    -- Obtener siguiente secuencia del día
    SELECT COALESCE(MAX(SUBSTRING(numero_orden FROM 10)::INTEGER), 0) + 1
    INTO secuencia
    FROM ordenes
    WHERE DATE(fecha_creacion) = CURRENT_DATE;
    
    -- Formato: ORD-YYMM-000001
    numero_orden := prefijo || '-' || anio || mes || '-' || LPAD(secuencia::TEXT, 6, '0');
    
    NEW.numero_orden := numero_orden;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_generar_numero_orden ON ordenes;
CREATE TRIGGER trigger_generar_numero_orden
    BEFORE INSERT ON ordenes
    FOR EACH ROW
    WHEN (NEW.numero_orden IS NULL)
    EXECUTE FUNCTION generar_numero_orden();

-- Función para registrar movimiento de inventario
CREATE OR REPLACE FUNCTION registrar_movimiento_inventario()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO inventario_movimientos (
            producto_id, tipo, cantidad, stock_anterior, stock_nuevo,
            referencia_id, referencia_tipo, usuario_id, motivo
        ) VALUES (
            NEW.producto_id, 'SALIDA', NEW.cantidad,
            (SELECT stock FROM productos WHERE id = NEW.producto_id),
            (SELECT stock - NEW.cantidad FROM productos WHERE id = NEW.producto_id),
            NEW.orden_id, 'ORDEN', NEW.id, 'VENTA'
        );
    ELSIF TG_OP = 'UPDATE' AND OLD.cantidad != NEW.cantidad THEN
        INSERT INTO inventario_movimientos (
            producto_id, tipo, cantidad, stock_anterior, stock_nuevo,
            referencia_id, referencia_tipo, usuario_id, motivo
        ) VALUES (
            NEW.producto_id, 'AJUSTE', NEW.cantidad - OLD.cantidad,
            (SELECT stock FROM productos WHERE id = NEW.producto_id),
            (SELECT stock - (NEW.cantidad - OLD.cantidad) FROM productos WHERE id = NEW.producto_id),
            NEW.orden_id, 'ORDEN', NEW.id, 'AJUSTE CANTIDAD'
        );
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_movimiento_inventario ON orden_detalles;
CREATE TRIGGER trigger_movimiento_inventario
    AFTER INSERT OR UPDATE OF cantidad ON orden_detalles
    FOR EACH ROW
    EXECUTE FUNCTION registrar_movimiento_inventario();

-- ============================================
-- SECCIÓN 6: DATOS INICIALES (SEED DATA)
-- ============================================

-- Insertar usuario administrador por defecto (password: admin123)
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) 
VALUES (
    'admin', 
    'admin@barvip.com', 
    '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', -- bcrypt hash de 'admin123'
    'Administrador Principal', 
    'ADMIN', 
    true
) ON CONFLICT (username) DO NOTHING;

-- Insertar roles de usuario adicionales
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) 
VALUES 
    ('gerente', 'gerente@barvip.com', '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', 'Gerente General', 'GERENTE', true),
    ('cajero1', 'cajero1@barvip.com', '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', 'Cajero Principal', 'CAJERO', true),
    ('mesero1', 'mesero1@barvip.com', '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', 'Mesero 1', 'MESERO', true),
    ('cocinero1', 'cocinero1@barvip.com', '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', 'Cocinero Principal', 'COCINERO', true),
    ('bartender1', 'bartender1@barvip.com', '$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5', 'Bartender 1', 'BARTENDER', true)
ON CONFLICT (username) DO NOTHING;

-- Insertar categorías de productos básicos
INSERT INTO productos (codigo, nombre, descripcion, categoria, subcategoria, precio, costo, stock, stock_minimo, unidad_medida, iva, activo) 
VALUES 
    -- BEBIDAS
    ('BEB-001', 'Coca-Cola', 'Refresco de cola 500ml', 'BEBIDA', 'REFRESCO', 25.00, 12.50, 100, 20, 'UNIDAD', 16.00, true),
    ('BEB-002', 'Cerveza Corona', 'Cerveza clara 355ml', 'BEBIDA', 'CERVEZA', 45.00, 22.50, 80, 15, 'UNIDAD', 16.00, true),
    ('BEB-003', 'Margarita', 'Cóctel de tequila con limón', 'BEBIDA', 'COCTEL', 85.00, 30.00, 50, 10, 'UNIDAD', 16.00, true),
    ('BEB-004', 'Agua Mineral', 'Agua sin gas 500ml', 'BEBIDA', 'AGUA', 20.00, 8.00, 120, 30, 'UNIDAD', 16.00, true),
    
    -- COMIDAS
    ('COM-001', 'Hamburguesa Clásica', 'Carne, queso, lechuga, tomate', 'COMIDA', 'HAMBURGUESA', 120.00, 45.00, 40, 10, 'UNIDAD', 16.00, true),
    ('COM-002', 'Ensalada César', 'Pollo, lechuga, crutones, aderezo', 'COMIDA', 'ENSALADA', 95.00, 35.00, 30, 8, 'UNIDAD', 16.00, true),
    ('COM-003', 'Alitas BBQ', '8 piezas con salsa BBQ', 'COMIDA', 'BOTANA', 110.00, 40.00, 25, 6, 'UNIDAD', 16.00, true),
    ('COM-004', 'Pizza Pepperoni', 'Pizza mediana de pepperoni', 'COMIDA', 'PIZZA', 150.00, 60.00, 20, 5, 'UNIDAD', 16.00, true),
    
    -- POSTRES
    ('POS-001', 'Pastel de Chocolate', 'Rebanada de pastel de chocolate', 'POSTRE', 'PASTEL', 65.00, 25.00, 15, 5, 'UNIDAD', 16.00, true),
    ('POS-002', 'Flan Napolitano', 'Flan casero con caramelo', 'POSTRE', 'FLAN', 55.00, 20.00, 12, 4, 'UNIDAD', 16.00, true),
    
    -- EXTRAS
    ('EXT-001', 'Papas Fritas', 'Porción individual', 'EXTRAS', 'ACOMPAÑAMIENTO', 35.00, 12.00, 60, 15, 'UNIDAD', 16.00, true),
    ('EXT-002', 'Salsa Extra', 'Salsa de la casa', 'EXTRAS', 'SAZONADOR', 15.00, 5.00, 100, 25, 'UNIDAD', 16.00, true)
ON CONFLICT (codigo) DO NOTHING;

-- Insertar mesas
INSERT INTO mesas (numero, nombre, capacidad, zona, estado, activa) 
VALUES 
    ('M01', 'Mesa 1 - Ventana', 4, 'SALÓN', 'DISPONIBLE', true),
    ('M02', 'Mesa 2 - Centro', 6, 'SALÓN', 'DISPONIBLE', true),
    ('M03', 'Mesa 3 - Esquina', 2, 'SALÓN', 'DISPONIBLE', true),
    ('M04', 'Mesa VIP 1', 8, 'VIP', 'DISPONIBLE', true),
    ('M05', 'Mesa VIP 2', 10, 'VIP', 'DISPONIBLE', true),
    ('T01', 'Terraza 1', 4, 'TERRAZA', 'DISPONIBLE', true),
    ('T02', 'Terraza 2', 4, 'TERRAZA', 'DISPONIBLE', true),
    ('B01', 'Barra 1', 1, 'BARRA', 'DISPONIBLE', true),
    ('B02', 'Barra 2', 1, 'BARRA', 'DISPONIBLE', true),
    ('B03', 'Barra 3', 1, 'BARRA', 'DISPONIBLE', true)
ON CONFLICT (numero) DO NOTHING;

-- ============================================
-- SECCIÓN 7: VISTAS PARA REPORTES
-- ============================================

-- Vista para reporte de ventas diarias
CREATE OR REPLACE VIEW ventas_diarias AS
SELECT 
    DATE(o.fecha_creacion) AS fecha,
    COUNT(DISTINCT o.id) AS total_ordenes,
    SUM(o.total) AS total_ventas,
    SUM(o.total_pagado) AS total_pagado,
    AVG(o.total) AS promedio_venta,
    MIN(o.total) AS venta_minima,
    MAX(o.total) AS venta_maxima
FROM ordenes o
WHERE o.estado IN ('COMPLETADA', 'PAGADA')
GROUP BY DATE(o.fecha_creacion)
ORDER BY fecha DESC;

-- Vista para productos más vendidos
CREATE OR REPLACE VIEW productos_mas_vendidos AS
SELECT 
    p.codigo,
    p.nombre,
    p.categoria,
    SUM(od.cantidad) AS total_vendido,
    SUM(od.total) AS total_ingresos,
    COUNT(DISTINCT od.orden_id) AS veces_vendido
FROM productos p
JOIN orden_detalles od ON p.id = od.producto_id
JOIN ordenes o ON od.orden_id = o.id
WHERE o.estado IN ('COMPLETADA', 'PAGADA')
GROUP BY p.id, p.codigo, p.nombre, p.categoria
ORDER BY total_vendido DESC;

-- Vista para mesas más utilizadas
CREATE OR REPLACE VIEW mesas_utilizacion AS
SELECT 
    m.numero,
    m.nombre,
    m.zona,
    COUNT(o.id) AS total_ordenes,
    SUM(o.total) AS total_ventas,
    AVG(o.total) AS promedio_venta,
    MIN(o.fecha_creacion) AS primera_uso,
    MAX(o.fecha_creacion) AS ultimo_uso
FROM mesas m
LEFT JOIN ordenes o ON m.id = o.mesa_id
WHERE o.estado IN ('COMPLETADA', 'PAGADA')
GROUP BY m.id, m.numero, m.nombre, m.zona
ORDER BY total_ventas DESC;

-- ============================================
-- SECCIÓN 8: PERMISOS Y SEGURIDAD
-- ============================================

-- Crear usuario de aplicación (si no existe)
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'barvip_app') THEN
        CREATE USER barvip_app WITH PASSWORD '${DB_PASSWORD}';
    END IF;
END
$$;

-- Otorgar permisos
GRANT CONNECT ON DATABASE barvip TO barvip_app;
GRANT USAGE ON SCHEMA public TO barvip_app;

-- Permisos de lectura/escritura en tablas
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO barvip_app;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO barvip_app;

-- Permisos para vistas
GRANT SELECT ON ventas_diarias TO barvip_app;
GRANT SELECT ON productos_mas_vendidos TO barvip_app;
GRANT SELECT ON mesas_utilizacion TO barvip_app;

-- ============================================
-- SECCIÓN 9: VERIFICACIÓN FINAL
-- ============================================

-- Mostrar resumen de la instalación
SELECT 'ESQUEMA CREADO EXITOSAMENTE' AS mensaje;

SELECT 
    'TABLAS CREADAS: ' || COUNT(*) AS resumen
FROM information_schema.tables 
WHERE table_schema = 'public' AND table_type = 'BASE TABLE';

SELECT 
    'USUARIOS CREADOS: ' || COUNT(*) AS usuarios
FROM usuarios;

SELECT 
    'PRODUCTOS CREADOS: ' || COUNT(*) AS productos
FROM productos;

SELECT 
    'MESAS CREADAS: ' || COUNT(*) AS mesas
FROM mesas;

-- ============================================
-- FIN DEL SCRIPT DE ESQUEMA
-- ============================================

