-- Corregir configuracion de Terminal T1 (Restaurante)
-- Debe permitir alcohol con limite de 2 bebidas

UPDATE terminal_config 
SET permite_alcohol = true, 
    limite_alcohol_por_cliente = 2 
WHERE codigo = 'T1';

-- Verificar
SELECT codigo, nombre, permite_alcohol, limite_alcohol_por_cliente 
FROM terminal_config 
ORDER BY codigo;
