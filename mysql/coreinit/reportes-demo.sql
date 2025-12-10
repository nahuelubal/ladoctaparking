-- ===========================================================
-- 02-reportes-demo.sql (VERSIÓN FINAL PARA TESIS)
-- DATOS DEMO COHERENTES PARA REPORTES Y MAPA DE ESPACIOS
-- ===========================================================

-- ===========================================================
-- 🔵 RESETEO DE ESTADOS
-- ===========================================================

-- Todos los espacios vuelven a LIBRE
UPDATE espacios SET estado = 'LIBRE';

-- Todos los tickets que estaban ACTIVO pasan a PAGADO
-- para no interferir con los datos demo
UPDATE tickets
SET estado      = 'PAGADO',
    hora_salida = NOW(),
    monto_total = 1000
WHERE estado = 'ACTIVO';


-- ===========================================================
-- 🔵 ESPACIOS OCUPADOS (20 EXACTOS)
-- ===========================================================

UPDATE espacios
SET estado = 'OCUPADO'
WHERE codigo IN (
                 'A1','A2','A3','A4','A5','A6','A7','A8','A9','A10',
                 'M1','M2','M3','M4','M5',
                 'C1','C2','C3','C4','C5'
    );


-- ===========================================================
-- 🔵 TICKETS ACTIVOS (20, UNO POR ESPACIO OCUPADO)
--    - Patentes válidas: formato LLLNNN (ej: AAA001)
--    - Hora de entrada: SIEMPRE entre 5 y 8 horas en el pasado
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, estado)
SELECT
    CONCAT('ACTIVE-', e.codigo)                                AS codigo_unico,
    CONCAT('AAA', LPAD(e.id, 3, '0'))                          AS patente,       -- LLLNNN
    e.tipo_vehiculo_id,
    e.id                                                       AS espacio_id,
    (
        SELECT t.id
        FROM tarifas t
        WHERE t.tipo_vehiculo_id = e.tipo_vehiculo_id
          AND t.activo = TRUE
        ORDER BY t.fecha_inicio DESC
                                                                  LIMIT 1
    )                                                          AS tarifa_id,
    NOW() - INTERVAL (300 + FLOOR(RAND() * 180)) MINUTE        AS hora_entrada,  -- 5–8 h atrás
    'ACTIVO'
FROM espacios e
WHERE e.estado = 'OCUPADO';


-- ===========================================================
-- 🔵 RESERVAS (3 ESPACIOS)
--    - Patentes nuevas Mercosur: LLNNNLL (ej: AE123AE)
--    - Horarios a futuro (es reserva)
-- ===========================================================

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente,
                      fecha_inicio, fecha_fin, estado)
VALUES
    (701, (SELECT id FROM espacios WHERE codigo = 'A30'), 1, 'AE123AE',
     NOW() + INTERVAL 1 HOUR,
     NOW() + INTERVAL 3 HOUR,
     'ACTIVA'),

    (702, (SELECT id FROM espacios WHERE codigo = 'A31'), 1, 'AB234CD',
     NOW() + INTERVAL 1 DAY,
     NOW() + INTERVAL 1 DAY + INTERVAL 3 HOUR,
     'ACTIVA'),

    (703, (SELECT id FROM espacios WHERE codigo = 'C6'),  3, 'AC345EF',
     NOW() + INTERVAL 2 DAY,
     NOW() + INTERVAL 2 DAY + INTERVAL 4 HOUR,
     'ACTIVA');

UPDATE espacios
SET estado = 'RESERVADO'
WHERE codigo IN ('A30','A31','C6');


-- ===========================================================
-- 🔵 TICKETS PAGADOS (ÚLTIMOS 4 DÍAS)
--    - Patentes válidas LLLNNN, todas distintas
--    - Horas siempre en el pasado
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
VALUES
    -- AYER
    ('PAY-D1-01','ABC123',1,(SELECT id FROM espacios WHERE codigo='A10'),1,
     NOW() - INTERVAL 1 DAY - INTERVAL 6 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR, 4000,'PAGADO'),

    ('PAY-D1-02','ABC456',2,(SELECT id FROM espacios WHERE codigo='M5'),2,
     NOW() - INTERVAL 1 DAY - INTERVAL 5 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 3 HOUR, 3000,'PAGADO'),

    -- HACE 2 DÍAS
    ('PAY-D2-01','ABD123',1,(SELECT id FROM espacios WHERE codigo='A11'),1,
     NOW() - INTERVAL 2 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 4 HOUR, 6000,'PAGADO'),

    ('PAY-D2-02','ABD456',3,(SELECT id FROM espacios WHERE codigo='C4'),3,
     NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 5 HOUR, 7500,'PAGADO'),

    -- HACE 3 DÍAS
    ('PAY-D3-01','ABE123',1,(SELECT id FROM espacios WHERE codigo='A12'),1,
     NOW() - INTERVAL 3 DAY - INTERVAL 9 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 6 HOUR, 8000,'PAGADO'),

    ('PAY-D3-02','ABE456',2,(SELECT id FROM espacios WHERE codigo='M6'),2,
     NOW() - INTERVAL 3 DAY - INTERVAL 10 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 7 HOUR, 4500,'PAGADO'),

    -- HACE 4 DÍAS
    ('PAY-D4-01','ABF123',1,(SELECT id FROM espacios WHERE codigo='A13'),1,
     NOW() - INTERVAL 4 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR, 7000,'PAGADO'),

    ('PAY-D4-02','ABF456',3,(SELECT id FROM espacios WHERE codigo='C5'),3,
     NOW() - INTERVAL 4 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 4 HOUR, 9000,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'PAY-%';


-- ===========================================================
-- 🔵 INGRESOS DIARIOS (30 DÍAS)
--    - 1 ticket por día hacia atrás (30 días)
--    - Patentes válidas LLLNNN (GHI201..GHI230)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
SELECT
    CONCAT('DAY-', seq)                                      AS codigo_unico,
    CONCAT('GHI', LPAD(seq + 200, 3, '0'))                   AS patente,      -- GHI201..GHI230
    1,
    (SELECT id FROM espacios WHERE codigo='A10'),
    1,
    CURDATE() - INTERVAL seq DAY                             AS hora_entrada, -- siempre < ahora
    CURDATE() - INTERVAL seq DAY + INTERVAL 1 HOUR           AS hora_salida,
    2000 + seq * 50,
    'PAGADO'
FROM (
    SELECT 1 seq UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
    SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
    SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
    SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION
    SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION
    SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30
    ) d;

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'DAY-%';


-- ===========================================================
-- 🔵 ABONOS VENCIDOS (12 MESES)
--    - Patentes válidas LLLNNN (JKL300..JKL311)
-- ===========================================================

INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id,
                              patente, fecha_inicio, fecha_fin, estado)
SELECT
    800 + seq                                      AS usuario_id,
    (SELECT id FROM espacios WHERE codigo='A15')   AS espacio_id,
    1                                             AS tipo_vehiculo_id,
    1                                             AS tarifa_id,
    CONCAT('JKL', LPAD(seq + 300, 3, '0'))        AS patente,       -- JKL300..JKL311
    CURDATE() - INTERVAL (seq + 2) MONTH          AS fecha_inicio,
    CURDATE() - INTERVAL  seq     MONTH           AS fecha_fin,
    'VENCIDO'
FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11
    ) m;


-- ===========================================================
-- 🔵 INGRESOS "PEAK" (2)
--    - Tickets de alto monto para picos de consumo
--    - Patentes válidas LLLNNN (MNO400, MNO411)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('PEAK-4','MNO400',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     CURDATE() - INTERVAL 4 DAY,
     CURDATE() - INTERVAL 4 DAY + INTERVAL 5 HOUR,
     15000 + 4  * 800,'PAGADO'),

    ('PEAK-11','MNO411',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     CURDATE() - INTERVAL 11 DAY,
     CURDATE() - INTERVAL 11 DAY + INTERVAL 5 HOUR,
     15000 + 11 * 800,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT id, 2, monto_total, hora_salida, 'COMPLETADO'
FROM tickets
WHERE codigo_unico LIKE 'PEAK-%';


-- ===========================================================
-- 🔵 NOTIFICACIONES DE DEMO PARA DASHBOARD
-- ===========================================================

INSERT INTO notificaciones
(canal, destinatario, asunto, cuerpo, tipo, estado, usuario_id, creado_en, enviado_en, error)
VALUES
    -- Enviada correctamente
    ('EMAIL', 'cliente1@test.com', 'Bienvenida',
     '<p>Hola, gracias por registrarte en La Docta Parking.</p>',
     'GENERICA', 'ENVIADA', 101,
     NOW() - INTERVAL 3 DAY,
     NOW() - INTERVAL 3 DAY,
     NULL),

    -- Pendiente de envío
    ('EMAIL', 'usuario2@test.com', 'Tu abono está por vencer',
     '<p>Recordá que tu abono mensual vence en 5 días.</p>',
     'ABONO_VENCE', 'PENDIENTE', 102,
     NOW() - INTERVAL 1 DAY,
     NULL,
     NULL),

    -- Fallida
    ('EMAIL', 'cliente3@test.com', 'Error al procesar tu pago',
     '<p>No pudimos debitar el pago del abono. Intentá nuevamente.</p>',
     'GENERICA', 'FALLIDA', 103,
     NOW() - INTERVAL 2 DAY,
     NULL,
     'SMTP connection timeout'),

    -- Recordatorio de reserva
    ('EMAIL', 'cliente4@test.com', 'Recordatorio de reserva',
     '<p>Tu reserva comienza en 2 horas.</p>',
     'RESERVA', 'ENVIADA', 104,
     NOW() - INTERVAL 12 HOUR,
     NOW() - INTERVAL 12 HOUR,
     NULL),

    -- Abono vencido (para dashboard)
    ('EMAIL', 'cliente5@test.com', 'Tu abono ha vencido',
     '<p>Tu abono mensual venció ayer. Renovalo para evitar inconvenientes.</p>',
     'ABONO_VENCIDO', 'PENDIENTE', 105,
     NOW() - INTERVAL 1 DAY,
     NULL,
     NULL);
