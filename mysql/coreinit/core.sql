-- ===========================================
--  TABLAS BASE
-- ===========================================

CREATE TABLE IF NOT EXISTS tipo_vehiculos (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              nombre VARCHAR(50) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS tarifas (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       tipo_vehiculo_id BIGINT NOT NULL,
                                       monto_por_hora DECIMAL(10,2) NOT NULL,
    monto_por_dia DECIMAL(10,2),
    monto_mensual DECIMAL(10,2),
    activo BOOLEAN DEFAULT TRUE,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME,
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
    );

CREATE TABLE IF NOT EXISTS espacios (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        codigo VARCHAR(20) NOT NULL UNIQUE,
    estado ENUM('LIBRE','OCUPADO','RESERVADO','MANTENIMIENTO') DEFAULT 'LIBRE',
    tipo_vehiculo_id BIGINT NOT NULL,
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
    );

CREATE TABLE IF NOT EXISTS tickets (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       codigo_unico VARCHAR(50) NOT NULL UNIQUE,
    patente VARCHAR(20) NOT NULL,
    tipo_vehiculo_id BIGINT NOT NULL,
    espacio_id BIGINT,
    tarifa_id BIGINT,
    hora_entrada DATETIME NOT NULL,
    hora_salida DATETIME,
    monto_total DECIMAL(10,2),
    estado ENUM('ACTIVO','PAGADO','CANCELADO','PENDIENTE_PAGO') DEFAULT 'ACTIVO',
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id),
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tarifa_id) REFERENCES tarifas(id)
    );

CREATE TABLE IF NOT EXISTS metodos_pago (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            nombre VARCHAR(50) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS reservas (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        usuario_id BIGINT NOT NULL,
                                        espacio_id BIGINT,
                                        tipo_vehiculo_id BIGINT NOT NULL,
                                        patente VARCHAR(20) NOT NULL,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NOT NULL,
    estado ENUM('ACTIVA','CANCELADA','FINALIZADA') DEFAULT 'ACTIVA',
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
    );

CREATE TABLE IF NOT EXISTS abonos_mensuales (
                                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                usuario_id BIGINT NOT NULL,
                                                espacio_id BIGINT NOT NULL,
                                                tipo_vehiculo_id BIGINT NOT NULL,
                                                tarifa_id BIGINT NOT NULL,
                                                patente VARCHAR(20) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado ENUM('ACTIVO','VENCIDO','CANCELADO') DEFAULT 'ACTIVO',
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id),
    FOREIGN KEY (tarifa_id) REFERENCES tarifas(id)
    );

CREATE TABLE IF NOT EXISTS pagos (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     ticket_id BIGINT NULL,
                                     abono_id BIGINT NULL,
                                     metodo_pago_id BIGINT NOT NULL,
                                     monto DECIMAL(10,2) NOT NULL,
    fecha_pago DATETIME NOT NULL,
    estado ENUM('PENDIENTE','COMPLETADO','FALLIDO') DEFAULT 'PENDIENTE',
    FOREIGN KEY (ticket_id) REFERENCES tickets(id),
    FOREIGN KEY (abono_id) REFERENCES abonos_mensuales(id),
    FOREIGN KEY (metodo_pago_id) REFERENCES metodos_pago(id)
    );
-- ===========================================
--  SEED BÁSICO
-- ===========================================

INSERT INTO tipo_vehiculos (nombre)
VALUES ('Auto'), ('Moto'), ('Camioneta');

INSERT INTO tarifas (tipo_vehiculo_id, monto_por_hora, monto_por_dia, monto_mensual, activo, fecha_inicio)
VALUES
    (1,2000,10000,70000,TRUE,NOW()),
    (2,1500, 8000,40000,TRUE,NOW()),
    (3,2500,12000,85000,TRUE,NOW());

INSERT INTO metodos_pago (nombre)
VALUES ('Efectivo'), ('Mercado Pago');

-- 50 autos
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('A', n), 'LIBRE', 1
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
      SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
      SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
      SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION
      SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION
      SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30 UNION
      SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION SELECT 35 UNION
      SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION SELECT 40 UNION
      SELECT 41 UNION SELECT 42 UNION SELECT 43 UNION SELECT 44 UNION SELECT 45 UNION
      SELECT 46 UNION SELECT 47 UNION SELECT 48 UNION SELECT 49 UNION SELECT 50) AS numbers;

-- 20 motos
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('M', n), 'LIBRE', 2
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
      SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
      SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
      SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) AS numbers;

-- 10 camionetas
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('C', n), 'LIBRE', 3
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
      SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) AS numbers;
-- ===========================================================
--  🔵 OCUPACIÓN FUERTE PARA PRUEBAS
-- ===========================================================

UPDATE espacios
SET estado='OCUPADO'
WHERE codigo IN (
                 'A1','A2','A3','A4','A5','A6','A7','A8','A9','A10',
                 'M1','M2','M3','M4','M5',
                 'C1','C2','C3','C4','C5'
    );

-- Tickets activos sobre esos espacios
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, estado)
SELECT
    CONCAT('DEMO-', codigo),
    CONCAT('PRU', id),
    tipo_vehiculo_id,
    id,
    tipo_vehiculo_id,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND()*180) MINUTE),
    'ACTIVO'
FROM espacios
WHERE estado='OCUPADO';

-- ===========================================================
--  🔵 TICKETS ACTIVOS AHORA (para ocupación actual)
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id,
                     tarifa_id, hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('TCK-ACT-01','AA101AA',1,(SELECT id FROM espacios WHERE codigo='A1'),1,
     NOW() - INTERVAL 90 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-02','BB202BB',1,(SELECT id FROM espacios WHERE codigo='A2'),1,
     NOW() - INTERVAL 40 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-03','CC303CC',1,(SELECT id FROM espacios WHERE codigo='A3'),1,
     NOW() - INTERVAL 25 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-04','DD404DD',1,(SELECT id FROM espacios WHERE codigo='A4'),1,
     NOW() - INTERVAL 70 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-05','EE505EE',1,(SELECT id FROM espacios WHERE codigo='A5'),1,
     NOW() - INTERVAL 15 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-06','FF606FF',1,(SELECT id FROM espacios WHERE codigo='A6'),1,
     NOW() - INTERVAL 110 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-07','GG707GG',1,(SELECT id FROM espacios WHERE codigo='A7'),1,
     NOW() - INTERVAL 55 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-08','HH808HH',1,(SELECT id FROM espacios WHERE codigo='A8'),1,
     NOW() - INTERVAL 35 MINUTE, NULL, NULL,'ACTIVO'),

    ('TCK-ACT-09','MM101MM',2,(SELECT id FROM espacios WHERE codigo='M1'),2,
     NOW() - INTERVAL 80 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-10','NN202NN',2,(SELECT id FROM espacios WHERE codigo='M2'),2,
     NOW() - INTERVAL 50 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-11','OO303OO',2,(SELECT id FROM espacios WHERE codigo='M3'),2,
     NOW() - INTERVAL 20 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-12','PP404PP',2,(SELECT id FROM espacios WHERE codigo='M4'),2,
     NOW() - INTERVAL 10 MINUTE, NULL, NULL,'ACTIVO'),

    ('TCK-ACT-13','QQ505QQ',3,(SELECT id FROM espacios WHERE codigo='C1'),3,
     NOW() - INTERVAL 95 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-14','RR606RR',3,(SELECT id FROM espacios WHERE codigo='C2'),3,
     NOW() - INTERVAL 65 MINUTE, NULL, NULL,'ACTIVO'),
    ('TCK-ACT-15','SS707SS',3,(SELECT id FROM espacios WHERE codigo='C3'),3,
     NOW() - INTERVAL 30 MINUTE, NULL, NULL,'ACTIVO');

-- ===========================================================
--  🔵 TICKETS PAGADOS (últimos 4 días) para reportes
-- ===========================================================

INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id,
                     hora_entrada, hora_salida, monto_total, estado)
VALUES
    -- Ayer (-1)
    ('TCK-D1-01','DIA1A11',1,(SELECT id FROM espacios WHERE codigo='A10'),1,
     NOW() - INTERVAL 1 DAY - INTERVAL 6 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR,
     4000,'PAGADO'),
    ('TCK-D1-02','DIA1B22',2,(SELECT id FROM espacios WHERE codigo='M5'),2,
     NOW() - INTERVAL 1 DAY - INTERVAL 5 HOUR,
     NOW() - INTERVAL 1 DAY - INTERVAL 3 HOUR,
     3000,'PAGADO'),

    -- Hace 2 días
    ('TCK-D2-01','DIA2A33',1,(SELECT id FROM espacios WHERE codigo='A11'),1,
     NOW() - INTERVAL 2 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 4 HOUR,
     6000,'PAGADO'),
    ('TCK-D2-02','DIA2C44',3,(SELECT id FROM espacios WHERE codigo='C4'),3,
     NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 2 DAY - INTERVAL 5 HOUR,
     7500,'PAGADO'),

    -- Hace 3 días
    ('TCK-D3-01','DIA3A55',1,(SELECT id FROM espacios WHERE codigo='A12'),1,
     NOW() - INTERVAL 3 DAY - INTERVAL 9 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 6 HOUR,
     8000,'PAGADO'),
    ('TCK-D3-02','DIA3B66',2,(SELECT id FROM espacios WHERE codigo='M6'),2,
     NOW() - INTERVAL 3 DAY - INTERVAL 10 HOUR,
     NOW() - INTERVAL 3 DAY - INTERVAL 7 HOUR,
     4500,'PAGADO'),

    -- Hace 4 días
    ('TCK-D4-01','DIA4A77',1,(SELECT id FROM espacios WHERE codigo='A13'),1,
     NOW() - INTERVAL 4 DAY - INTERVAL 8 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR,
     7000,'PAGADO'),
    ('TCK-D4-02','DIA4C88',3,(SELECT id FROM espacios WHERE codigo='C5'),3,
     NOW() - INTERVAL 4 DAY - INTERVAL 7 HOUR,
     NOW() - INTERVAL 4 DAY - INTERVAL 4 HOUR,
     9000,'PAGADO');

-- Pagos correspondientes
INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT id, 2, monto_total, hora_salida, 'COMPLETADO'
FROM tickets
WHERE codigo_unico LIKE 'TCK-D%';

-- ===========================================================
--  🔵 ABONOS EXTRA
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
--  🔵 RESERVAS EXTRA (para reportes y agenda)
-- ===========================================================

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente,
                      fecha_inicio, fecha_fin, estado)
VALUES
    -- Hoy, rango 2 horas
    (701,(SELECT id FROM espacios WHERE codigo='A30'),1,'RES111AA',
     NOW() + INTERVAL 1 HOUR,
     NOW() + INTERVAL 3 HOUR,
     'ACTIVA'),

    -- Mañana
    (702,(SELECT id FROM espacios WHERE codigo='A31'),1,'RES222BB',
     NOW() + INTERVAL 1 DAY,
     NOW() + INTERVAL 1 DAY + INTERVAL 3 HOUR,
     'ACTIVA'),

    -- Pasado mañana
    (703,(SELECT id FROM espacios WHERE codigo='C6'),3,'RES333CC',
     NOW() + INTERVAL 2 DAY,
     NOW() + INTERVAL 2 DAY + INTERVAL 4 HOUR,
     'ACTIVA');

-- ===========================================================
-- 🔵 Marcamos espacios como RESERVADO
-- ===========================================================

UPDATE espacios
SET estado = 'RESERVADO'
WHERE codigo IN ('A30','A31','C6');
