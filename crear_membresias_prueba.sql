-- ============================================================================
-- CREAR MEMBRESIAS DE PRUEBA
-- ============================================================================

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo '   CREANDO MEMBRESIAS DE PRUEBA'
\echo '═══════════════════════════════════════════════════════════'
\echo ''

-- Membresías SILVER
INSERT INTO membresias (codigo_qr, nombre_completo, email, telefono, tipo_membresia, estado, fecha_inicio, fecha_vencimiento, descuento_porcentaje, dui_pasaporte)
VALUES 
    ('QR-SIL-001', 'Juan Carlos Pérez', 'juan.perez@email.com', '7777-1234', 'SILVER', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 5, '12345678-9'),
    ('QR-SIL-002', 'María Elena García', 'maria.garcia@email.com', '7777-5678', 'SILVER', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 5, '98765432-1');

-- Membresías GOLD
INSERT INTO membresias (codigo_qr, nombre_completo, email, telefono, tipo_membresia, estado, fecha_inicio, fecha_vencimiento, descuento_porcentaje, dui_pasaporte)
VALUES 
    ('QR-GLD-001', 'Roberto Martínez', 'roberto.martinez@email.com', '7777-9012', 'GOLD', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 10, '11223344-5'),
    ('QR-GLD-002', 'Ana Sofía López', 'ana.lopez@email.com', '7777-3456', 'GOLD', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 10, '55667788-9');

-- Membresías PLATINUM
INSERT INTO membresias (codigo_qr, nombre_completo, email, telefono, tipo_membresia, estado, fecha_inicio, fecha_vencimiento, descuento_porcentaje, dui_pasaporte)
VALUES 
    ('QR-PLT-001', 'Carlos Eduardo Romero', 'carlos.romero@email.com', '7777-7890', 'PLATINUM', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 15, '99887766-5'),
    ('QR-PLT-002', 'Laura Patricia Flores', 'laura.flores@email.com', '7777-2345', 'PLATINUM', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 15, '33445566-7');

-- Membresía BLACK (VIP)
INSERT INTO membresias (codigo_qr, nombre_completo, email, telefono, tipo_membresia, estado, fecha_inicio, fecha_vencimiento, descuento_porcentaje, dui_pasaporte)
VALUES 
    ('QR-BLK-001', 'Fernando José Campos', 'fernando.campos@email.com', '7777-6789', 'BLACK', 'ACTIVA', CURRENT_DATE, CURRENT_DATE + INTERVAL '2 years', 20, '77889900-1');

\echo ''
\echo '✅ Membresías de prueba creadas'
\echo ''

-- Mostrar membresías creadas
\echo 'Membresías creadas:'
SELECT codigo_qr, nombre_completo, tipo_membresia, descuento_porcentaje || '%' as descuento, estado
FROM membresias
ORDER BY tipo_membresia, nombre_completo;

\echo ''
\echo 'Totales por tipo:'
SELECT tipo_membresia, COUNT(*) as cantidad, AVG(descuento_porcentaje) || '%' as descuento_promedio
FROM membresias
WHERE estado = 'ACTIVA'
GROUP BY tipo_membresia
ORDER BY tipo_membresia;

\echo ''
\echo '═══════════════════════════════════════════════════════════'
\echo ''
