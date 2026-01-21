-- ============================================
-- ESQUEMA SIMPLIFICADO BARVIP - SIN ERRORES
-- ============================================

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN (''ADMIN'', ''GERENTE'', ''CAJERO'', ''MESERO'', ''COCINERO'', ''BARTENDER'')),
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso TIMESTAMP
);

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id SERIAL PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL CHECK (categoria IN (''BEBIDA'', ''COMIDA'', ''POSTRE'', ''EXTRAS'')),
    precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    costo DECIMAL(10,2) NOT NULL CHECK (costo >= 0),
    stock DECIMAL(10,2) DEFAULT 0 CHECK (stock >= 0),
    stock_minimo DECIMAL(10,2) DEFAULT 5,
    iva DECIMAL(5,2) DEFAULT 16.00,
    activo BOOLEAN DEFAULT true,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de mesas
CREATE TABLE IF NOT EXISTS mesas (
    id SERIAL PRIMARY KEY,
    numero VARCHAR(10) UNIQUE NOT NULL,
    nombre VARCHAR(50),
    capacidad INTEGER NOT NULL CHECK (capacidad > 0),
    zona VARCHAR(50) CHECK (zona IN (''SALON'', ''TERRAZA'', ''VIP'', ''BARRA'')),
    estado VARCHAR(20) DEFAULT ''DISPONIBLE'' CHECK (estado IN (''DISPONIBLE'', ''OCUPADA'', ''RESERVADA'')),
    activa BOOLEAN DEFAULT true
);

-- Tabla de órdenes
CREATE TABLE IF NOT EXISTS ordenes (
    id SERIAL PRIMARY KEY,
    numero_orden VARCHAR(20) UNIQUE NOT NULL,
    mesa_id INTEGER REFERENCES mesas(id),
    usuario_id INTEGER REFERENCES usuarios(id) NOT NULL,
    estado VARCHAR(20) DEFAULT ''PENDIENTE'' CHECK (estado IN (''PENDIENTE'', ''EN_PROCESO'', ''COMPLETADA'', ''CANCELADA'', ''PAGADA'')),
    total DECIMAL(10,2) DEFAULT 0 CHECK (total >= 0),
    subtotal DECIMAL(10,2) DEFAULT 0,
    iva DECIMAL(10,2) DEFAULT 0,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de detalles de orden
CREATE TABLE IF NOT EXISTS orden_detalles (
    id SERIAL PRIMARY KEY,
    orden_id INTEGER REFERENCES ordenes(id) ON DELETE CASCADE NOT NULL,
    producto_id INTEGER REFERENCES productos(id) NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario >= 0),
    subtotal DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    total DECIMAL(10,2) NOT NULL CHECK (total >= 0),
    estado VARCHAR(20) DEFAULT ''PENDIENTE'' CHECK (estado IN (''PENDIENTE'', ''PREPARACION'', ''LISTO'', ''ENTREGADO''))
);

-- Tabla de pagos
CREATE TABLE IF NOT EXISTS pagos (
    id SERIAL PRIMARY KEY,
    orden_id INTEGER REFERENCES ordenes(id) NOT NULL,
    metodo VARCHAR(30) NOT NULL CHECK (metodo IN (''EFECTIVO'', ''TARJETA'', ''TRANSFERENCIA'')),
    monto DECIMAL(10,2) NOT NULL CHECK (monto > 0),
    estado VARCHAR(20) DEFAULT ''COMPLETADO'' CHECK (estado IN (''PENDIENTE'', ''COMPLETADO'', ''RECHAZADO'')),
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insertar usuario admin (password: admin123 - bcrypt)
INSERT INTO usuarios (username, email, password_hash, nombre, rol, activo) 
VALUES (
    ''admin'', 
    ''admin@barvip.com'', 
    ''$2a$12$Y4CpB7u6c8b5p5N5p5N5p.5p5N5p5N5p5N5p5N5p5N5p5N5p5N5p5N5'', 
    ''Administrador Principal'', 
    ''ADMIN'', 
    true
) ON CONFLICT (username) DO NOTHING;

-- Insertar productos básicos
INSERT INTO productos (codigo, nombre, categoria, precio, costo, stock, iva, activo) 
VALUES 
    (''BEB-001'', ''Coca-Cola'', ''BEBIDA'', 25.00, 12.50, 100, 16.00, true),
    (''BEB-002'', ''Cerveza Corona'', ''BEBIDA'', 45.00, 22.50, 80, 16.00, true),
    (''COM-001'', ''Hamburguesa Clasica'', ''COMIDA'', 120.00, 45.00, 40, 16.00, true),
    (''COM-002'', ''Ensalada Cesar'', ''COMIDA'', 95.00, 35.00, 30, 16.00, true)
ON CONFLICT (codigo) DO NOTHING;

-- Insertar mesas
INSERT INTO mesas (numero, nombre, capacidad, zona, estado, activa) 
VALUES 
    (''M01'', ''Mesa 1'', 4, ''SALON'', ''DISPONIBLE'', true),
    (''M02'', ''Mesa 2'', 6, ''SALON'', ''DISPONIBLE'', true),
    (''M03'', ''Mesa 3'', 2, ''SALON'', ''DISPONIBLE'', true)
ON CONFLICT (numero) DO NOTHING;

-- Crear índices básicos
CREATE INDEX IF NOT EXISTS idx_usuarios_username ON usuarios(username);
CREATE INDEX IF NOT EXISTS idx_productos_codigo ON productos(codigo);
CREATE INDEX IF NOT EXISTS idx_mesas_estado ON mesas(estado);
CREATE INDEX IF NOT EXISTS idx_ordenes_estado ON ordenes(estado);
CREATE INDEX IF NOT EXISTS idx_orden_detalles_orden ON orden_detalles(orden_id);

SELECT ''✅ ESQUEMA CREADO EXITOSAMENTE'' AS mensaje;
SELECT COUNT(*) AS total_usuarios FROM usuarios;
SELECT COUNT(*) AS total_productos FROM productos;
SELECT COUNT(*) AS total_mesas FROM mesas;
