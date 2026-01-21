package com.barvip.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static HikariDataSource dataSource;
    
    public static void initialize() {
        try {
            Properties props = loadProperties();
            
            // Resolver variables de entorno con valores por defecto
            String dbUrl = resolveProperty(props.getProperty("db.url"), 
                "jdbc:postgresql://localhost:5432/barvip");
            String dbUsername = resolveProperty(props.getProperty("db.username"), 
                "postgres");
            String dbPassword = resolveProperty(props.getProperty("db.password"), 
                "Malt327");
            
            logger.info("===========================================");
            logger.info("Iniciando conexión a base de datos...");
            logger.info("URL: {}", dbUrl);
            logger.info("Usuario: {}", dbUsername);
            logger.info("===========================================");
            
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(dbUrl);
            config.setUsername(dbUsername);
            config.setPassword(dbPassword);
            config.setDriverClassName("org.postgresql.Driver");
            
            // Pool configuration
            config.setMaximumPoolSize(Integer.parseInt(
                resolveProperty(props.getProperty("db.pool.maximum.size"), "10")));
            config.setMinimumIdle(Integer.parseInt(
                resolveProperty(props.getProperty("db.pool.minimum.idle"), "2")));
            config.setConnectionTimeout(Long.parseLong(
                resolveProperty(props.getProperty("db.pool.connection.timeout"), "30000")));
            config.setIdleTimeout(Long.parseLong(
                resolveProperty(props.getProperty("db.pool.idle.timeout"), "600000")));
            config.setMaxLifetime(Long.parseLong(
                resolveProperty(props.getProperty("db.pool.max.lifetime"), "1800000")));
            
            // Performance optimizations
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            
            // Validación de conexión
            config.setConnectionTestQuery("SELECT 1");
            
            dataSource = new HikariDataSource(config);
            
            logger.info("✅ HikariCP pool initialized successfully");
            
            // Verificar conexión
            try (Connection testConn = dataSource.getConnection()) {
                logger.info("✅ Database connection test successful");
            }
            
            createTablesIfNotExist();
            verificarColumnasFaltantes();
            
            logger.info("✅ Database initialized successfully");
            logger.info("===========================================");
            
        } catch (Exception e) {
            logger.error("❌ Failed to initialize database", e);
            throw new RuntimeException("Database initialization failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Resuelve propiedades con formato ${VAR:default} o devuelve el valor directo
     */
    private static String resolveProperty(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        
        String trimmedValue = value.trim();
        
        // Si el valor contiene ${VAR:default}, extraer y resolver
        if (trimmedValue.startsWith("${") && trimmedValue.endsWith("}")) {
            String content = trimmedValue.substring(2, trimmedValue.length() - 1);
            
            // Buscar el separador ':'
            int colonIndex = content.indexOf(':');
            if (colonIndex > 0) {
                String envVarName = content.substring(0, colonIndex);
                String envDefaultValue = content.substring(colonIndex + 1);
                
                // Intentar obtener de variable de entorno
                String envValue = System.getenv(envVarName);
                if (envValue != null && !envValue.trim().isEmpty()) {
                    logger.debug("Using environment variable {} = {}", envVarName, envValue);
                    return envValue;
                } else {
                    logger.debug("Environment variable {} not found, using default: {}", 
                        envVarName, envDefaultValue);
                    return envDefaultValue;
                }
            }
        }
        
        // Si no tiene formato especial, devolver el valor tal cual
        return trimmedValue;
    }
    
    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
                logger.info("✅ Properties file loaded successfully");
            } else {
                logger.warn("⚠️  application.properties not found, using defaults");
            }
        } catch (IOException e) {
            logger.warn("⚠️  Could not load properties file, using defaults: {}", e.getMessage());
        }
        return props;
    }
    
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            initialize();
        }
        return dataSource.getConnection();
    }
    
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed");
        }
    }
    
    private static void createTablesIfNotExist() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            logger.info("Creating database schema...");
            
            // Crear tipo enum para estado de mesa
            stmt.execute("""
                DO $$ BEGIN
                    CREATE TYPE estado_mesa AS ENUM ('DISPONIBLE', 'OCUPADA', 'RESERVADA', 'LIMPIEZA', 'MANTENIMIENTO');
                EXCEPTION
                    WHEN duplicate_object THEN null;
                END $$;
            """);
            
            // Tabla de usuarios
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id SERIAL PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    nombre VARCHAR(100) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    rol VARCHAR(20) NOT NULL,
                    activo BOOLEAN DEFAULT true,
                    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    ultimo_acceso TIMESTAMP,
                    CONSTRAINT chk_rol CHECK (rol IN ('ADMIN', 'GERENTE', 'CAJERO', 'MESERO', 'INVENTARIO'))
                )
            """);
            
            // Tabla de membresías
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS membresias (
                    id SERIAL PRIMARY KEY,
                    codigo_qr VARCHAR(100) UNIQUE NOT NULL,
                    nombre_completo VARCHAR(150) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    telefono VARCHAR(20),
                    tipo_membresia VARCHAR(20) NOT NULL,
                    estado VARCHAR(20) DEFAULT 'ACTIVA',
                    fecha_inicio DATE NOT NULL,
                    fecha_vencimiento DATE NOT NULL,
                    gasto_total DECIMAL(10, 2) DEFAULT 0,
                    puntos_acumulados INTEGER DEFAULT 0,
                    descuento_porcentaje INTEGER DEFAULT 0,
                    notas TEXT,
                    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT chk_tipo CHECK (tipo_membresia IN ('SILVER', 'GOLD', 'PLATINUM', 'BLACK')),
                    CONSTRAINT chk_estado CHECK (estado IN ('ACTIVA', 'VENCIDA', 'SUSPENDIDA', 'CANCELADA'))
                )
            """);
            
            // Tabla de categorías
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS categorias (
                    id SERIAL PRIMARY KEY,
                    nombre VARCHAR(50) UNIQUE NOT NULL,
                    descripcion TEXT,
                    activo BOOLEAN DEFAULT true
                )
            """);
            
            // Tabla de productos
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS productos (
                    id SERIAL PRIMARY KEY,
                    codigo_barras VARCHAR(50) UNIQUE NOT NULL,
                    nombre VARCHAR(150) NOT NULL,
                    descripcion TEXT,
                    categoria_id INTEGER REFERENCES categorias(id),
                    precio_venta DECIMAL(10, 2) NOT NULL,
                    precio_costo DECIMAL(10, 2),
                    stock_actual INTEGER DEFAULT 0,
                    stock_minimo INTEGER DEFAULT 0,
                    unidad_medida VARCHAR(20) DEFAULT 'UNIDAD',
                    activo BOOLEAN DEFAULT true,
                    imagen_url VARCHAR(255),
                    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT chk_precio CHECK (precio_venta >= 0),
                    CONSTRAINT chk_stock CHECK (stock_actual >= 0)
                )
            """);
            
            // Tabla de mesas
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS mesas (
                    id BIGSERIAL PRIMARY KEY,
                    numero_mesa VARCHAR(10) NOT NULL UNIQUE,
                    ubicacion VARCHAR(50) NOT NULL,
                    capacidad INTEGER NOT NULL CHECK (capacidad > 0),
                    estado estado_mesa NOT NULL DEFAULT 'DISPONIBLE',
                    hora_ocupacion TIMESTAMP,
                    orden_actual_id BIGINT,
                    nombre_reserva VARCHAR(100),
                    hora_reserva TIMESTAMP,
                    notas_reserva TEXT,
                    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT chk_capacidad CHECK (capacidad BETWEEN 1 AND 20)
                )
            """);
            
            // Tabla de órdenes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ordenes (
                    id BIGSERIAL PRIMARY KEY,
                    numero_orden VARCHAR(20) UNIQUE NOT NULL,
                    mesa_id BIGINT REFERENCES mesas(id),
                    membresia_id INTEGER REFERENCES membresias(id),
                    usuario_id INTEGER REFERENCES usuarios(id),
                    estado VARCHAR(20) DEFAULT 'ABIERTA',
                    tipo_factura VARCHAR(20),
                    subtotal DECIMAL(10, 2) DEFAULT 0,
                    descuento DECIMAL(10, 2) DEFAULT 0,
                    impuesto DECIMAL(10, 2) DEFAULT 0,
                    total DECIMAL(10, 2) DEFAULT 0,
                    nombre_cliente VARCHAR(150),
                    dui_cliente VARCHAR(20),
                    nit_cliente VARCHAR(20),
                    direccion_cliente VARCHAR(200),
                    telefono_cliente VARCHAR(20),
                    codigo_factura_mh VARCHAR(100),
                    fecha_facturacion_mh TIMESTAMP,
                    facturada BOOLEAN DEFAULT false,
                    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    fecha_cierre TIMESTAMP,
                    CONSTRAINT chk_estado_orden CHECK (estado IN (
                        'ABIERTA', 'PROCESANDO', 'LISTA', 'SERVIDA',
                        'PENDIENTE_PAGO', 'PAGO_PARCIAL', 'PAGADA',
                        'STANDBY', 'COMPLETADA', 'CANCELADA'
                    ))
                )
            """);
            
            // Tabla de detalles de orden - CON COLUMNA destino_preparacion
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orden_detalles (
                    id BIGSERIAL PRIMARY KEY,
                    orden_id BIGINT REFERENCES ordenes(id) ON DELETE CASCADE,
                    producto_id INTEGER REFERENCES productos(id),
                    cantidad INTEGER NOT NULL,
                    precio_unitario DECIMAL(10, 2) NOT NULL,
                    subtotal DECIMAL(10, 2) NOT NULL,
                    notas TEXT,
                    destino_preparacion VARCHAR(20),
                    preparado BOOLEAN DEFAULT false,
                    hora_preparacion TIMESTAMP,
                    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Tabla de pagos
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS pagos (
                    id BIGSERIAL PRIMARY KEY,
                    orden_id BIGINT REFERENCES ordenes(id) ON DELETE CASCADE,
                    metodo_pago VARCHAR(30) NOT NULL,
                    monto DECIMAL(10, 2) NOT NULL,
                    referencia VARCHAR(100),
                    banco VARCHAR(50),
                    ultimos_digitos VARCHAR(4),
                    codigo_autorizacion VARCHAR(50),
                    monto_recibido DECIMAL(10, 2),
                    cambio DECIMAL(10, 2),
                    confirmado BOOLEAN DEFAULT false,
                    fecha_confirmacion TIMESTAMP,
                    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Tabla de movimientos de inventario
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS inventario_movimientos (
                    id BIGSERIAL PRIMARY KEY,
                    producto_id INTEGER REFERENCES productos(id),
                    tipo_movimiento VARCHAR(20) NOT NULL,
                    cantidad INTEGER NOT NULL,
                    stock_anterior INTEGER NOT NULL,
                    stock_nuevo INTEGER NOT NULL,
                    usuario_id INTEGER REFERENCES usuarios(id),
                    referencia VARCHAR(100),
                    notas TEXT,
                    fecha_movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT chk_tipo_mov CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA', 'AJUSTE', 'VENTA', 'DEVOLUCION'))
                )
            """);
            
            // Tabla de auditoría
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS auditoria (
                    id BIGSERIAL PRIMARY KEY,
                    tabla VARCHAR(50) NOT NULL,
                    operacion VARCHAR(20) NOT NULL,
                    registro_id INTEGER,
                    usuario_id INTEGER REFERENCES usuarios(id),
                    datos_anteriores JSONB,
                    datos_nuevos JSONB,
                    ip_address VARCHAR(45),
                    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            logger.info("✅ Tables created/verified successfully");
            
            // Insertar datos iniciales
            insertarDatosIniciales(stmt);
            
        } catch (SQLException e) {
            logger.error("❌ Error creating database schema", e);
            throw new RuntimeException("Failed to create database schema", e);
        }
    }
    
    private static void verificarColumnasFaltantes() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Verificar si la columna destino_preparacion existe en orden_detalles
            try {
                stmt.executeQuery("SELECT destino_preparacion FROM orden_detalles LIMIT 1");
                logger.info("✅ Column 'destino_preparacion' exists in orden_detalles");
            } catch (SQLException e) {
                // La columna no existe, agregarla
                logger.warn("⚠️  Column 'destino_preparacion' not found, adding it...");
                stmt.execute("ALTER TABLE orden_detalles ADD COLUMN IF NOT EXISTS destino_preparacion VARCHAR(20)");
                logger.info("✅ Column 'destino_preparacion' added successfully");
            }
            
            // Crear índices después de asegurar que las columnas existen
            crearIndices(stmt);
            
        } catch (SQLException e) {
            logger.error("❌ Error verifying/adding missing columns", e);
        }
    }
    
    private static void crearIndices(Statement stmt) throws SQLException {
        // Índices generales
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_membresias_qr ON membresias(codigo_qr)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_productos_barcode ON productos(codigo_barras)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_ordenes_fecha ON ordenes(fecha_creacion)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_ordenes_estado ON ordenes(estado)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_inventario_fecha ON inventario_movimientos(fecha_movimiento)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_mesas_estado ON mesas(estado)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_mesas_ubicacion ON mesas(ubicacion)");
        
        // Índices para sistema de ventas
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_orden_detalles_orden ON orden_detalles(orden_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_orden_detalles_destino ON orden_detalles(destino_preparacion)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_orden_detalles_preparado ON orden_detalles(preparado) WHERE preparado = false");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_pagos_orden ON pagos(orden_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_pagos_fecha ON pagos(fecha_creacion)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_pagos_confirmado ON pagos(confirmado) WHERE confirmado = true");
        
        logger.info("✅ Indexes created/verified successfully");
    }
    
    private static void insertarDatosIniciales(Statement stmt) throws SQLException {
        // Usuario admin por defecto (password: admin)
        stmt.execute("""
            INSERT INTO usuarios (username, password_hash, nombre, email, rol)
            VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 
                    'Administrador', 'admin@barvip.com', 'ADMIN')
            ON CONFLICT (username) DO NOTHING
        """);
        
        // Categorías iniciales
        stmt.execute("""
            INSERT INTO categorias (nombre, descripcion) VALUES
                ('Licores', 'Bebidas alcohólicas destiladas'),
                ('Vinos', 'Vinos tintos, blancos y rosados'),
                ('Cervezas', 'Cervezas nacionales e importadas'),
                ('Cócteles', 'Bebidas preparadas'),
                ('Bebidas', 'Bebidas sin alcohol'),
                ('Botanas', 'Snacks y entradas')
            ON CONFLICT (nombre) DO NOTHING
        """);
        
        // Productos de prueba para ventas
        stmt.execute("""
            INSERT INTO productos (codigo_barras, nombre, descripcion, categoria_id, precio_venta, stock_actual) 
            SELECT 'TEST001', 'Cerveza Nacional', 'Cerveza local 12oz', 
                   (SELECT id FROM categorias WHERE nombre = 'Cervezas' LIMIT 1),
                   2.50, 100
            WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo_barras = 'TEST001')
        """);
        
        stmt.execute("""
            INSERT INTO productos (codigo_barras, nombre, descripcion, categoria_id, precio_venta, stock_actual) 
            SELECT 'TEST002', 'Hamburguesa Clásica', 'Hamburguesa con queso y papas', 
                   (SELECT id FROM categorias WHERE nombre = 'Botanas' LIMIT 1),
                   8.99, 50
            WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo_barras = 'TEST002')
        """);
        
        stmt.execute("""
            INSERT INTO productos (codigo_barras, nombre, descripcion, categoria_id, precio_venta, stock_actual) 
            SELECT 'TEST003', 'Café Americano', 'Café negro americano', 
                   (SELECT id FROM categorias WHERE nombre = 'Bebidas' LIMIT 1),
                   1.75, 200
            WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo_barras = 'TEST003')
        """);
        
        // Mesas iniciales
        stmt.execute("""
            INSERT INTO mesas (numero_mesa, ubicacion, capacidad, estado) 
            SELECT * FROM (VALUES
                ('M1', 'Interior', 4, 'DISPONIBLE'::estado_mesa),
                ('M2', 'Interior', 4, 'DISPONIBLE'::estado_mesa),
                ('M3', 'Interior', 2, 'DISPONIBLE'::estado_mesa),
                ('M4', 'Interior', 2, 'DISPONIBLE'::estado_mesa),
                ('M5', 'Interior', 6, 'DISPONIBLE'::estado_mesa),
                ('M6', 'Interior', 6, 'DISPONIBLE'::estado_mesa),
                ('M7', 'Interior', 8, 'DISPONIBLE'::estado_mesa),
                ('M8', 'Interior', 8, 'DISPONIBLE'::estado_mesa),
                ('T1', 'Terraza', 4, 'DISPONIBLE'::estado_mesa),
                ('T2', 'Terraza', 4, 'DISPONIBLE'::estado_mesa),
                ('T3', 'Terraza', 2, 'DISPONIBLE'::estado_mesa),
                ('T4', 'Terraza', 2, 'DISPONIBLE'::estado_mesa),
                ('T5', 'Terraza', 6, 'DISPONIBLE'::estado_mesa),
                ('T6', 'Terraza', 6, 'DISPONIBLE'::estado_mesa),
                ('V1', 'VIP', 4, 'DISPONIBLE'::estado_mesa),
                ('V2', 'VIP', 6, 'DISPONIBLE'::estado_mesa),
                ('V3', 'VIP', 8, 'DISPONIBLE'::estado_mesa),
                ('V4', 'VIP', 10, 'DISPONIBLE'::estado_mesa),
                ('B1', 'Barra', 1, 'DISPONIBLE'::estado_mesa),
                ('B2', 'Barra', 1, 'DISPONIBLE'::estado_mesa),
                ('B3', 'Barra', 1, 'DISPONIBLE'::estado_mesa),
                ('B4', 'Barra', 1, 'DISPONIBLE'::estado_mesa),
                ('B5', 'Barra', 1, 'DISPONIBLE'::estado_mesa),
                ('B6', 'Barra', 1, 'DISPONIBLE'::estado_mesa)
            ) AS v(numero_mesa, ubicacion, capacidad, estado)
            WHERE NOT EXISTS (SELECT 1 FROM mesas WHERE mesas.numero_mesa = v.numero_mesa)
        """);
        
        logger.info("✅ Initial data inserted successfully");
    }
}
