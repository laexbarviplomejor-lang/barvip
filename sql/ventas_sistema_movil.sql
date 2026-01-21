-- =====================================================
-- EXTENSIÓN: SISTEMA MÓVIL PARA TABLETS/SMARTPHONES
-- =====================================================

-- =====================================================
-- 1. SESIONES MÓVILES (Tablets/Smartphones)
-- =====================================================
CREATE TABLE IF NOT EXISTS sesiones_moviles (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER REFERENCES usuarios(id),
    terminal_codigo VARCHAR(10) REFERENCES terminal_config(codigo),
    dispositivo_id VARCHAR(255) UNIQUE NOT NULL,
    dispositivo_nombre VARCHAR(255),
    tipo_dispositivo VARCHAR(50),          -- 'TABLET', 'SMARTPHONE'
    sistema_operativo VARCHAR(50),         -- 'Android', 'iOS'
    token_acceso TEXT NOT NULL,
    ip_address VARCHAR(50),
    fecha_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultima_actividad TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activa BOOLEAN DEFAULT true
);

-- Índices para autenticación rápida
CREATE INDEX IF NOT EXISTS idx_sesion_token ON sesiones_moviles(token_acceso);
CREATE INDEX IF NOT EXISTS idx_sesion_dispositivo ON sesiones_moviles(dispositivo_id);
CREATE INDEX IF NOT EXISTS idx_sesion_usuario ON sesiones_moviles(usuario_id, activa);

-- =====================================================
-- 2. COLA DE SINCRONIZACIÓN MÓVIL
-- =====================================================
CREATE TABLE IF NOT EXISTS sync_queue (
    id SERIAL PRIMARY KEY,
    sesion_movil_id INTEGER REFERENCES sesiones_moviles(id) ON DELETE CASCADE,
    tipo_operacion VARCHAR(50) NOT NULL,  -- 'ORDEN_NUEVA', 'ORDEN_UPDATE', 'PRODUCTO_SYNC'
    datos_json TEXT NOT NULL,
    estado VARCHAR(20) DEFAULT 'PENDIENTE', -- 'PENDIENTE', 'PROCESADO', 'ERROR'
    intentos INTEGER DEFAULT 0,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_procesado TIMESTAMP,
    error_mensaje TEXT
);

CREATE INDEX IF NOT EXISTS idx_sync_estado ON sync_queue(estado, fecha_creacion);
CREATE INDEX IF NOT EXISTS idx_sync_sesion ON sync_queue(sesion_movil_id);

-- =====================================================
-- 3. CONFIGURACIÓN DE ACCESO MÓVIL
-- =====================================================
CREATE TABLE IF NOT EXISTS movil_config (
    id SERIAL PRIMARY KEY,
    terminal_codigo VARCHAR(10) REFERENCES terminal_config(codigo),
    permite_acceso_movil BOOLEAN DEFAULT true,
    max_dispositivos_concurrentes INTEGER DEFAULT 5,
    timeout_sesion_minutos INTEGER DEFAULT 480,  -- 8 horas
    requiere_autenticacion_biometrica BOOLEAN DEFAULT false,
    actualizado_por INTEGER REFERENCES usuarios(id),
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Configuración inicial para cada terminal
INSERT INTO movil_config (terminal_codigo, permite_acceso_movil, max_dispositivos_concurrentes)
VALUES 
    ('T1', true, 10),   -- Restaurante: hasta 10 tablets
    ('T2', false, 0),   -- Bar: solo terminal fija
    ('T3', true, 5)     -- Cafetería: hasta 5 tablets
ON CONFLICT DO NOTHING;

-- =====================================================
-- 4. LOG DE ACTIVIDAD MÓVIL
-- =====================================================
CREATE TABLE IF NOT EXISTS movil_actividad_log (
    id SERIAL PRIMARY KEY,
    sesion_movil_id INTEGER REFERENCES sesiones_moviles(id),
    accion VARCHAR(100) NOT NULL,
    orden_id INTEGER REFERENCES ordenes(id),
    mesa_id INTEGER REFERENCES mesas(id),
    detalles_json TEXT,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_actividad_sesion ON movil_actividad_log(sesion_movil_id, fecha_hora);

-- =====================================================
-- 5. FUNCIONES PARA GESTIÓN DE SESIONES MÓVILES
-- =====================================================

-- Función para crear/renovar sesión móvil
CREATE OR REPLACE FUNCTION crear_sesion_movil(
    p_usuario_id INTEGER,
    p_terminal_codigo VARCHAR,
    p_dispositivo_id VARCHAR,
    p_dispositivo_nombre VARCHAR,
    p_tipo_dispositivo VARCHAR,
    p_sistema_operativo VARCHAR,
    p_ip_address VARCHAR
) RETURNS TABLE(token TEXT, sesion_id INTEGER) AS $$
DECLARE
    v_token TEXT;
    v_sesion_id INTEGER;
    v_permite_movil BOOLEAN;
    v_max_dispositivos INTEGER;
    v_dispositivos_activos INTEGER;
BEGIN
    -- Verificar si el terminal permite acceso móvil
    SELECT permite_acceso_movil, max_dispositivos_concurrentes
    INTO v_permite_movil, v_max_dispositivos
    FROM movil_config
    WHERE terminal_codigo = p_terminal_codigo;
    
    IF NOT v_permite_movil THEN
        RAISE EXCEPTION 'Terminal % no permite acceso móvil', p_terminal_codigo;
    END IF;
    
    -- Contar dispositivos activos
    SELECT COUNT(*) INTO v_dispositivos_activos
    FROM sesiones_moviles
    WHERE terminal_codigo = p_terminal_codigo
    AND activa = true
    AND ultima_actividad > (NOW() - INTERVAL '8 hours');
    
    IF v_dispositivos_activos >= v_max_dispositivos THEN
        RAISE EXCEPTION 'Máximo de dispositivos alcanzado para terminal %', p_terminal_codigo;
    END IF;
    
    -- Generar token único
    v_token := encode(gen_random_bytes(32), 'base64');
    
    -- Desactivar sesión anterior del mismo dispositivo
    UPDATE sesiones_moviles
    SET activa = false
    WHERE dispositivo_id = p_dispositivo_id;
    
    -- Crear nueva sesión
    INSERT INTO sesiones_moviles (
        usuario_id, terminal_codigo, dispositivo_id, dispositivo_nombre,
        tipo_dispositivo, sistema_operativo, token_acceso, ip_address
    ) VALUES (
        p_usuario_id, p_terminal_codigo, p_dispositivo_id, p_dispositivo_nombre,
        p_tipo_dispositivo, p_sistema_operativo, v_token, p_ip_address
    ) RETURNING id INTO v_sesion_id;
    
    RETURN QUERY SELECT v_token, v_sesion_id;
END;
$$ LANGUAGE plpgsql;

-- Función para validar token y actualizar actividad
CREATE OR REPLACE FUNCTION validar_token_movil(p_token TEXT)
RETURNS TABLE(
    valido BOOLEAN,
    sesion_id INTEGER,
    usuario_id INTEGER,
    terminal_codigo VARCHAR
) AS $$
BEGIN
    -- Actualizar última actividad
    UPDATE sesiones_moviles
    SET ultima_actividad = NOW()
    WHERE token_acceso = p_token
    AND activa = true;
    
    -- Retornar info de la sesión
    RETURN QUERY
    SELECT 
        true as valido,
        sm.id as sesion_id,
        sm.usuario_id,
        sm.terminal_codigo
    FROM sesiones_moviles sm
    WHERE sm.token_acceso = p_token
    AND sm.activa = true
    AND sm.ultima_actividad > (NOW() - INTERVAL '8 hours');
    
    IF NOT FOUND THEN
        RETURN QUERY SELECT false, NULL::INTEGER, NULL::INTEGER, NULL::VARCHAR;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Función para cerrar sesión móvil
CREATE OR REPLACE FUNCTION cerrar_sesion_movil(p_token TEXT)
RETURNS BOOLEAN AS $$
BEGIN
    UPDATE sesiones_moviles
    SET activa = false
    WHERE token_acceso = p_token;
    
    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- 6. TRIGGER PARA LIMPIAR SESIONES EXPIRADAS
-- =====================================================
CREATE OR REPLACE FUNCTION limpiar_sesiones_expiradas()
RETURNS TRIGGER AS $$
BEGIN
    -- Desactivar sesiones inactivas por más de 8 horas
    UPDATE sesiones_moviles
    SET activa = false
    WHERE activa = true
    AND ultima_actividad < (NOW() - INTERVAL '8 hours');
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Ejecutar limpieza cada hora (esto debería ejecutarse por un cron job)
-- Por ahora, se ejecutará cuando se inserte una nueva sesión
CREATE TRIGGER trigger_limpiar_sesiones
    AFTER INSERT ON sesiones_moviles
    FOR EACH STATEMENT
    EXECUTE FUNCTION limpiar_sesiones_expiradas();

-- =====================================================
-- VERIFICACIÓN
-- =====================================================
SELECT 'Sistema móvil configurado correctamente' as mensaje;
SELECT 'Terminales con acceso móvil: ' || COUNT(*) as terminales 
FROM movil_config WHERE permite_acceso_movil = true;
