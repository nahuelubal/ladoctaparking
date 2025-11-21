-- ===========================================================
-- 02-reportes-demo.sql (VERSIÓN FINAL CORREGIDA)
-- DATOS DEMO COHERENTES PARA REPORTES Y MAPA DE ESPACIOS
-- ===========================================================

-- ===========================================================
-- 🔵 RESETEO DE ESTADOS PARA EVITAR INCOHERENCIAS
-- ===========================================================

UPDATE espacios SET estado = 'LIBRE';

-- Todos los tickets activos previos pasan a PAGADO para no interferir
UPDATE tickets
SET estado = 'PAGADO',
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
-- 🔵 TICKETS ACTIVOS (20 EXACTOS, UNO POR CADA ESPACIO OCUPADO)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, estado)
SELECT
    CONCAT('ACTIVE-', e.codigo),
    CONCAT('PAT', e.id),
    e.tipo_vehiculo_id,
    e.id,
    e.tipo_vehiculo_id,
    NOW() - INTERVAL FLOOR(RAND() * 150) MINUTE,
    'ACTIVO'
FROM espacios e
WHERE e.estado = 'OCUPADO';


-- ===========================================================
-- 🔵 RESERVAS (3 ESPACIOS)
-- ===========================================================

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente,
                      fecha_inicio, fecha_fin, estado)
VALUES
    (701, (SELECT id FROM espacios WHERE codigo='A30'), 1, 'RES111AA',
     NOW() + INTERVAL 1 HOUR, NOW() + INTERVAL 3 HOUR, 'ACTIVA'),

    (702, (SELECT id FROM espacios WHERE codigo='A31'), 1, 'RES222BB',
     NOW() + INTERVAL 1 DAY, NOW() + INTERVAL 1 DAY + INTERVAL 3 HOUR, 'ACTIVA'),

    (703, (SELECT id FROM espacios WHERE codigo='C6'), 3, 'RES333CC',
     NOW() + INTERVAL 2 DAY, NOW() + INTERVAL 2 DAY + INTERVAL 4 HOUR, 'ACTIVA');

UPDATE espacios
SET estado='RESERVADO'
WHERE codigo IN ('A30','A31','C6');


-- ===========================================================
-- 🔵 TICKETS PAGADOS (ÚLTIMOS 4 DÍAS)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
VALUES
    -- AYER
    ('PAY-D1-01','DIA1A11',1,(SELECT id FROM espacios WHERE codigo='A10'),1,
     NOW() - INTERVAL 1 DAY - INTERVAL 6 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR, 4000,'PAGADO'),

    ('PAY-D1-02','DIA1B22',2,(SELECT id FROM espacios WHERE codigo='M5'),2,
     NOW() - INTERVAL 1 DAY - INTERVAL 5 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 3 HOUR, 3000,'PAGADO'),

    -- HACE 2 DÍAS
    ('PAY-D2-01','DIA2A33',1,(SELECT id FROM espacios WHERE codigo='A11'),1,
     NOW() - INTERVAL 2 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 4 HOUR, 6000,'PAGADO'),

    ('PAY-D2-02','DIA2C44',3,(SELECT id FROM espacios WHERE codigo='C4'),3,
     NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 5 HOUR, 7500,'PAGADO'),

    -- HACE 3 DÍAS
    ('PAY-D3-01','DIA3A55',1,(SELECT id FROM espacios WHERE codigo='A12'),1,
     NOW() - INTERVAL 3 DAY - INTERVAL 9 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 6 HOUR, 8000,'PAGADO'),

    ('PAY-D3-02','DIA3B66',2,(SELECT id FROM espacios WHERE codigo='M6'),2,
     NOW() - INTERVAL 3 DAY - INTERVAL 10 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 7 HOUR, 4500,'PAGADO'),

    -- HACE 4 DÍAS
    ('PAY-D4-01','DIA4A77',1,(SELECT id FROM espacios WHERE codigo='A13'),1,
     NOW() - INTERVAL 4 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR, 7000,'PAGADO'),

    ('PAY-D4-02','DIA4C88',3,(SELECT id FROM espacios WHERE codigo='C5'),3,
     NOW() - INTERVAL 4 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 4 HOUR, 9000,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'PAY-%';


-- ===========================================================
-- 🔵 INGRESOS DIARIOS (30 DÍAS)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
SELECT
    CONCAT('DAY-', seq),
    CONCAT('RD', seq, 'AA'),
    1,
    (SELECT id FROM espacios WHERE codigo='A10'),
    1,
    CURDATE() - INTERVAL seq DAY,
    CURDATE() - INTERVAL seq DAY + INTERVAL 1 HOUR,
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
-- ===========================================================

INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id,
                              patente, fecha_inicio, fecha_fin, estado)
SELECT
    800 + seq,
    (SELECT id FROM espacios WHERE codigo='A15'),
    1,
    1,
    CONCAT('AV', seq, 'ZZ'),
    CURDATE() - INTERVAL (seq + 2) MONTH,
    CURDATE() - INTERVAL seq MONTH,
    'VENCIDO'
FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11
    ) m;


-- ===========================================================
-- 🔵 INGRESOS PEAK (2)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('PEAK-4','PK4',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     CURDATE() - INTERVAL 4 DAY,
     CURDATE() - INTERVAL 4 DAY + INTERVAL 5 HOUR,
     15000 + 4 * 800,'PAGADO'),

    ('PEAK-11','PK11',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     CURDATE() - INTERVAL 11 DAY,
     CURDATE() - INTERVAL 11 DAY + INTERVAL 5 HOUR,
     15000 + 11 * 800,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT id, 2, monto_total, hora_salida, 'COMPLETADO'
FROM tickets
WHERE codigo_unico LIKE 'PEAK-%';
-- ===========================================================
-- 🔵 NOTIFICACIONES DEMO (ENVIADAS, PENDIENTES Y FALLIDAS)
-- ===========================================================

INSERT INTO notificaciones
(canal, destinatario, asunto, cuerpo, tipo, estado, usuario_id, creado_en, enviado_en, error)
VALUES
    -- 🔹 Notificaciones enviadas correctamente
    ('EMAIL', 'cliente1@test.com', 'Bienvenido/a a LaDoctaParking',
     '<p>Tu cuenta fue creada con éxito. ¡Gracias por registrarte!</p>',
     'GENERICA', 'ENVIADA', 101,
     NOW() - INTERVAL 3 DAY,
     NOW() - INTERVAL 3 DAY,
     NULL),

    ('EMAIL', 'cliente2@test.com', 'Pago recibido',
     '<p>Tu pago fue procesado correctamente. ¡Gracias por utilizar el servicio!</p>',
     'PAGO_OK', 'ENVIADA', 102,
     NOW() - INTERVAL 2 DAY,
     NOW() - INTERVAL 2 DAY,
     NULL),

    -- 🔹 Notificaciones pendientes (para mostrar alertas)
    ('EMAIL', 'cliente3@test.com', 'Tu abono está por vencer',
     '<p>Recordá que tu abono mensual vence en 5 días.</p>',
     'ABONO_VENCE', 'PENDIENTE', 103,
     NOW() - INTERVAL 1 DAY,
     NULL,
     NULL),

    ('EMAIL', 'cliente4@test.com', 'Reserva confirmada',
     '<p>Tu reserva fue creada con éxito. Te esperamos en el horario indicado.</p>',
     'RESERVA', 'PENDIENTE', 104,
     NOW() - INTERVAL 12 HOUR,
     NULL,
     NULL),

    -- 🔹 Notificaciones fallidas (para reportes de errores)
    ('EMAIL', 'cliente5@test.com', 'Error en tu pago',
     '<p>No pudimos procesar tu pago. Intentá nuevamente o contactanos.</p>',
     'ERROR_PAGO', 'FALLIDA', 105,
     NOW() - INTERVAL 3 DAY,
     NULL,
     'SMTP timeout error'),

    ('EMAIL', 'cliente6@test.com', 'Error al enviar notificación',
     '<p>Se produjo un error inesperado. Estamos verificando la situación.</p>',
     'GENERICA', 'FALLIDA', 106,
     NOW() - INTERVAL 2 DAY,
     NULL,
     'Connection refused');
