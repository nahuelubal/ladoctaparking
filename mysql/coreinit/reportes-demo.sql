-- ===========================================================
-- 02-reportes-demo.sql
-- DEMO DE REPORTES • Ocupación • Ingresos • Abonos vencidos
-- ===========================================================


-- ===========================================================
-- 🔧 AGREGAMOS COLUMNA FALTANTE (si no existe)
-- ===========================================================

ALTER TABLE tickets
    ADD COLUMN IF NOT EXISTS es_reserva BOOLEAN NOT NULL DEFAULT FALSE;


-- ===========================================================
-- 🔵 OCUPACIÓN FUERTE PARA PRUEBAS
-- ===========================================================

UPDATE espacios
SET estado='OCUPADO'
WHERE codigo IN (
                 'A1','A2','A3','A4','A5','A6','A7','A8','A9','A10',
                 'M1','M2','M3','M4','M5',
                 'C1','C2','C3','C4','C5'
    );


-- Tickets activos sobre esos espacios (DEMO-xxx)
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, estado, es_reserva)
SELECT
    CONCAT('DEMO-', codigo),
    CONCAT('PRU', id),
    tipo_vehiculo_id,
    id,
    tipo_vehiculo_id,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND()*180) MINUTE),
    'ACTIVO',
    FALSE
FROM espacios
WHERE estado='OCUPADO';


-- ===========================================================
-- 🔵 USUARIOS DEMO
-- ===========================================================

INSERT INTO usuarios (id, nombre, email, password, rol)
VALUES
    (2,   'Cliente Demo 2',   'cliente2@test.com',  '1234', 'CLIENTE'),
    (601, 'Cliente Demo 601', 'cliente601@test.com','1234', 'CLIENTE'),
    (602, 'Cliente Demo 602', 'cliente602@test.com','1234', 'CLIENTE'),
    (603, 'Cliente Demo 603', 'cliente603@test.com','1234', 'CLIENTE'),
    (604, 'Cliente Demo 604', 'cliente604@test.com','1234', 'CLIENTE'),
    (800, 'Cliente Demo 800', 'cliente800@test.com','1234', 'CLIENTE'),
    (801, 'Cliente Demo 801', 'cliente801@test.com','1234', 'CLIENTE'),
    (802, 'Cliente Demo 802', 'cliente802@test.com','1234', 'CLIENTE'),
    (803, 'Cliente Demo 803', 'cliente803@test.com','1234', 'CLIENTE'),
    (804, 'Cliente Demo 804', 'cliente804@test.com','1234', 'CLIENTE'),
    (805, 'Cliente Demo 805', 'cliente805@test.com','1234', 'CLIENTE'),
    (806, 'Cliente Demo 806', 'cliente806@test.com','1234', 'CLIENTE'),
    (807, 'Cliente Demo 807', 'cliente807@test.com','1234', 'CLIENTE'),
    (808, 'Cliente Demo 808', 'cliente808@test.com','1234', 'CLIENTE'),
    (809, 'Cliente Demo 809', 'cliente809@test.com','1234', 'CLIENTE'),
    (810, 'Cliente Demo 810', 'cliente810@test.com','1234', 'CLIENTE'),
    (811, 'Cliente Demo 811', 'cliente811@test.com','1234', 'CLIENTE');


-- ===========================================================
-- 🔵 TICKETS ACTIVOS AHORA (para ocupación actual)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id,
                     tarifa_id, hora_entrada, hora_salida, monto_total, estado, es_reserva)
VALUES
    ('TCK-ACT-01','AA101AA',1,(SELECT id FROM espacios WHERE codigo='A1'),1,
     NOW() - INTERVAL 90 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-02','BB202BB',1,(SELECT id FROM espacios WHERE codigo='A2'),1,
     NOW() - INTERVAL 40 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-03','CC303CC',1,(SELECT id FROM espacios WHERE codigo='A3'),1,
     NOW() - INTERVAL 25 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-04','DD404DD',1,(SELECT id FROM espacios WHERE codigo='A4'),1,
     NOW() - INTERVAL 70 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-05','EE505EE',1,(SELECT id FROM espacios WHERE codigo='A5'),1,
     NOW() - INTERVAL 15 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-06','FF606FF',1,(SELECT id FROM espacios WHERE codigo='A6'),1,
     NOW() - INTERVAL 110 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-07','GG707GG',1,(SELECT id FROM espacios WHERE codigo='A7'),1,
     NOW() - INTERVAL 55 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-08','HH808HH',1,(SELECT id FROM espacios WHERE codigo='A8'),1,
     NOW() - INTERVAL 35 MINUTE, NULL, NULL,'ACTIVO',FALSE),

    ('TCK-ACT-09','MM101MM',2,(SELECT id FROM espacios WHERE codigo='M1'),2,
     NOW() - INTERVAL 80 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-10','NN202NN',2,(SELECT id FROM espacios WHERE codigo='M2'),2,
     NOW() - INTERVAL 50 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-11','OO303OO',2,(SELECT id FROM espacios WHERE codigo='M3'),2,
     NOW() - INTERVAL 20 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-12','PP404PP',2,(SELECT id FROM espacios WHERE codigo='M4'),2,
     NOW() - INTERVAL 10 MINUTE, NULL, NULL,'ACTIVO',FALSE),

    ('TCK-ACT-13','QQ505QQ',3,(SELECT id FROM espacios WHERE codigo='C1'),3,
     NOW() - INTERVAL 95 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-14','RR606RR',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     NOW() - INTERVAL 65 MINUTE, NULL, NULL,'ACTIVO',FALSE),
    ('TCK-ACT-15','SS707SS',3,(SELECT id FROM espacios WHERE codigo='C3'),3,
     NOW() - INTERVAL 30 MINUTE, NULL, NULL,'ACTIVO',FALSE);


-- ===========================================================
-- 🔧 DEMO-% → PAGADO + PAGOS
-- ===========================================================

UPDATE tickets
SET hora_salida = NOW() - INTERVAL FLOOR(RAND() * 60) MINUTE,
    monto_total = 2000 + FLOOR(RAND() * 3000),
    estado = 'PAGADO'
WHERE codigo_unico LIKE 'DEMO-%';

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'DEMO-%'
  AND t.monto_total IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM pagos p WHERE p.ticket_id = t.id
);


-- ===========================================================
-- 🔵 TICKETS PAGADOS (ULTIMOS 4 DÍAS)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado, es_reserva)
VALUES
    ('TCK-D1-01','DIA1A11',1,(SELECT id FROM espacios WHERE codigo='A10'),1,
     NOW() - INTERVAL 1 DAY - INTERVAL 6 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR, 4000,'PAGADO',FALSE),
    ('TCK-D1-02','DIA1B22',2,(SELECT id FROM espacios WHERE codigo='M5'),2,
     NOW() - INTERVAL 1 DAY - INTERVAL 5 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 3 HOUR, 3000,'PAGADO',FALSE),

    ('TCK-D2-01','DIA2A33',1,(SELECT id FROM espacios WHERE codigo='A11'),1,
     NOW() - INTERVAL 2 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 4 HOUR, 6000,'PAGADO',FALSE),
    ('TCK-D2-02','DIA2C44',3,(SELECT id FROM espacios WHERE codigo='C4'),3,
     NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 5 HOUR, 7500,'PAGADO',FALSE),

    ('TCK-D3-01','DIA3A55',1,(SELECT id FROM espacios WHERE codigo='A12'),1,
     NOW() - INTERVAL 3 DAY - INTERVAL 9 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 6 HOUR, 8000,'PAGADO',FALSE),
    ('TCK-D3-02','DIA3B66',2,(SELECT id FROM espacios WHERE codigo='M6'),2,
     NOW() - INTERVAL 3 DAY - INTERVAL 10 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 7 HOUR, 4500,'PAGADO',FALSE),

    ('TCK-D4-01','DIA4A77',1,(SELECT id FROM espacios WHERE codigo='A13'),1,
     NOW() - INTERVAL 4 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR, 7000,'PAGADO',FALSE),
    ('TCK-D4-02','DIA4C88',3,(SELECT id FROM espacios WHERE codigo='C5'),3,
     NOW() - INTERVAL 4 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 4 HOUR, 9000,'PAGADO',FALSE);

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'TCK-D%';


-- ===========================================================
-- 🔵 ABONOS EXTRA
-- ===========================================================

INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id,
                              patente, fecha_inicio, fecha_fin, estado)
VALUES
    (601,(SELECT id FROM espacios WHERE codigo='A20'),1,1,'VV111VV',
     CURDATE() - INTERVAL 70 DAY,
     CURDATE() - INTERVAL 10 DAY,'VENCIDO'),

    (602,(SELECT id FROM espacios WHERE codigo='A21'),1,1,'VV222VV',
     CURDATE() - INTERVAL 50 DAY,
     CURDATE() - INTERVAL 5 DAY,'VENCIDO'),

    (603,(SELECT id FROM espacios WHERE codigo='A22'),1,1,'AA999AA',
     CURDATE() - INTERVAL 5 DAY,
     CURDATE() + INTERVAL 25 DAY,'ACTIVO'),

    (604,(SELECT id FROM espacios WHERE codigo='M7'),2,2,'MM777MM',
     CURDATE() - INTERVAL 3 DAY,
     CURDATE() + INTERVAL 27 DAY,'ACTIVO');


-- ===========================================================
-- 🔵 RESERVAS EXTRA
-- ===========================================================

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente,
                      fecha_inicio, fecha_fin, estado)
VALUES
    (701,(SELECT id FROM espacios WHERE codigo='A30'),1,'RES111AA',
     NOW() + INTERVAL 1 HOUR,
     NOW() + INTERVAL 3 HOUR,'ACTIVA'),

    (702,(SELECT id FROM espacios WHERE codigo='A31'),1,'RES222BB',
     NOW() + INTERVAL 1 DAY,
     NOW() + INTERVAL 1 DAY + INTERVAL 3 HOUR,'ACTIVA'),

    (703,(SELECT id FROM espacios WHERE codigo='C6'),3,'RES333CC',
     NOW() + INTERVAL 2 DAY,
     NOW() + INTERVAL 2 DAY + INTERVAL 4 HOUR,'ACTIVA');


UPDATE espacios
SET estado = 'RESERVADO'
WHERE codigo IN ('A30','A31','C6');


-- ===========================================================
-- 🔵 NOTIFICACIONES DEMO
-- ===========================================================

INSERT INTO notificaciones
(canal, destinatario, asunto, cuerpo, tipo, estado, usuario_id, creado_en, enviado_en, error)
VALUES
    ('EMAIL','cliente1@test.com','Bienvenida',
     '<p>Hola, gracias por registrarte.</p>',
     'GENERICA','ENVIADA',101,NOW() - INTERVAL 3 DAY,NOW() - INTERVAL 3 DAY,NULL),

    ('EMAIL','usuario2@test.com','Tu abono está por vencer',
     '<p>Recordá que tu abono mensual vence en 5 días.</p>',
     'ABONO_VENCE','PENDIENTE',102,NOW() - INTERVAL 1 DAY,NULL,NULL),

    ('EMAIL','cliente3@test.com','Error al procesar tu pago',
     '<p>No pudimos debitar el pago del abono. Intentá nuevamente.</p>',
     'GENERICA','FALLIDA',103,NOW() - INTERVAL 2 DAY,NULL,'SMTP connection timeout');


-- ===========================================================
-- 🔵 INGRESOS DIARIOS (últimos 30 días)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado, es_reserva)
SELECT
    CONCAT('REP-DIA-', d.seq),
    CONCAT('RD', d.seq, 'AA'),
    1,
    (SELECT id FROM espacios WHERE codigo='A10'),
    1,
    CURDATE() - INTERVAL d.seq DAY,
    CURDATE() - INTERVAL d.seq DAY + INTERVAL 1 HOUR,
    (2000 + d.seq * 50),
    'PAGADO',
    FALSE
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
WHERE t.codigo_unico LIKE 'REP-DIA-%';


-- ===========================================================
-- 🔵 INGRESOS MENSUALES (12 meses)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado, es_reserva)
SELECT
    CONCAT('REP-MES-', m.seq),
    CONCAT('RM', m.seq, 'BB'),
    1,
    (SELECT id FROM espacios WHERE codigo='A11'),
    1,
    DATE_FORMAT(CURDATE() - INTERVAL m.seq MONTH, '%Y-%m-15'),
    DATE_FORMAT(CURDATE() - INTERVAL m.seq MONTH, '%Y-%m-15') + INTERVAL 2 HOUR,
    (30000 + m.seq * 2000),
    'PAGADO',
    FALSE
FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11
    ) m;

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'REP-MES-%';


-- ===========================================================
-- 🔵 INGRESOS ANUALES (5 años)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado, es_reserva)
SELECT
    CONCAT('REP-ANIO-', a.seq),
    CONCAT('RA', a.seq, 'CC'),
    3,
    (SELECT id FROM espacios WHERE codigo='C2'),
    3,
    DATE_FORMAT(CURDATE() - INTERVAL a.seq YEAR, '%Y-06-01'),
    DATE_FORMAT(CURDATE() - INTERVAL a.seq YEAR, '%Y-06-01') + INTERVAL 3 HOUR,
    (150000 + a.seq * 10000),
    'PAGADO',
    FALSE
FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4
    ) a;

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'REP-ANIO-%';


-- ===========================================================
-- 🔵 ABONOS VENCIDOS POR MES
-- ===========================================================

INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id,
                              patente, fecha_inicio, fecha_fin, estado)
SELECT
    800 + m.seq,
    (SELECT id FROM espacios WHERE codigo='A15'),
    1,
    1,
    CONCAT('AV', m.seq, 'ZZ'),
    CURDATE() - INTERVAL (m.seq + 2) MONTH,
    CURDATE() - INTERVAL m.seq MONTH,
    'VENCIDO'
FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11
    ) m;


-- ===========================================================
-- 🔵 Picos de ingresos (gráficos)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado, es_reserva)
VALUES
    ('REP-PEAK-01','ZZ111ZZ',1,(SELECT id FROM espacios WHERE codigo='A12'),1,
     CURDATE() - INTERVAL 4 DAY,
     CURDATE() - INTERVAL 4 DAY + INTERVAL 6 HOUR,
     15000,'PAGADO',FALSE),

    ('REP-PEAK-02','YY222YY',3,(SELECT id FROM espacios WHERE codigo='C7'),3,
     CURDATE() - INTERVAL 11 DAY,
     CURDATE() - INTERVAL 11 DAY + INTERVAL 5 HOUR,
     18000,'PAGADO',FALSE);

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.codigo_unico LIKE 'REP-PEAK-%';
