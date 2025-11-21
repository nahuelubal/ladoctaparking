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
--  SEED BASE (MÍNIMO NECESARIO)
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

-- Espacios iniciales (70 espacios reales)
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('A', n), 'LIBRE', 1
FROM (
         SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
         SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
         SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
         SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20 UNION
         SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION SELECT 25 UNION
         SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION SELECT 30 UNION
         SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION SELECT 35 UNION
         SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION SELECT 40 UNION
         SELECT 41 UNION SELECT 42 UNION SELECT 43 UNION SELECT 44 UNION SELECT 45 UNION
         SELECT 46 UNION SELECT 47 UNION SELECT 48 UNION SELECT 49 UNION SELECT 50
     ) AS numbers;

INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('M', n), 'LIBRE', 2
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
      SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
      SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
      SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20) AS numbers;


-- 50 Autos (A1-A50)
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('A1','OCUPADO',1),('A2','OCUPADO',1),('A3','RESERVADO',1),('A4','RESERVADO',1),
                                                            ('A5','LIBRE',1),('A6','LIBRE',1),('A7','LIBRE',1),('A8','LIBRE',1),('A9','LIBRE',1),
                                                            ('A10','LIBRE',1),('A11','LIBRE',1),('A12','LIBRE',1),('A13','LIBRE',1),('A14','LIBRE',1),
                                                            ('A15','LIBRE',1),('A16','OCUPADO',1),('A17','OCUPADO',1),('A18','LIBRE',1),('A19','LIBRE',1),
                                                            ('A20','LIBRE',1),('A21','RESERVADO',1),('A22','LIBRE',1),('A23','LIBRE',1),('A24','LIBRE',1),
                                                            ('A25','LIBRE',1),('A26','LIBRE',1),('A27','LIBRE',1),('A28','LIBRE',1),('A29','LIBRE',1),
                                                            ('A30','LIBRE',1),('A31','LIBRE',1),('A32','LIBRE',1),('A33','LIBRE',1),('A34','LIBRE',1),
                                                            ('A35','LIBRE',1),('A36','LIBRE',1),('A37','LIBRE',1),('A38','LIBRE',1),('A39','LIBRE',1),
                                                            ('A40','LIBRE',1),('A41','LIBRE',1),('A42','LIBRE',1),('A43','LIBRE',1),('A44','LIBRE',1),
                                                            ('A45','LIBRE',1),('A46','LIBRE',1),('A47','LIBRE',1),('A48','LIBRE',1),('A49','LIBRE',1),
                                                            ('A50','LIBRE',1);

-- 20 Motos (M1-M20)
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('M1','LIBRE',2),('M2','OCUPADO',2),('M3','OCUPADO',2),('M4','RESERVADO',2),
                                                            ('M5','LIBRE',2),('M6','LIBRE',2),('M7','LIBRE',2),('M8','LIBRE',2),('M9','LIBRE',2),
                                                            ('M10','LIBRE',2),('M11','LIBRE',2),('M12','LIBRE',2),('M13','LIBRE',2),('M14','LIBRE',2),
                                                            ('M15','LIBRE',2),('M16','MANTENIMIENTO',2),('M17','LIBRE',2),('M18','LIBRE',2),('M19','LIBRE',2),('M20','LIBRE',2);

-- 10 Camionetas (C1-C10)
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('C1','OCUPADO',3),('C2','LIBRE',3),('C3','RESERVADO',3),
                                                            ('C4','LIBRE',3),('C5','LIBRE',3),('C6','LIBRE',3),('C7','LIBRE',3),
                                                            ('C8','LIBRE',3),('C9','LIBRE',3),('C10','LIBRE',3);

-- =========================
-- TICKETS + INGRESOS
-- =========================
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id, hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('TCK-1001','AA111AA',1,(SELECT id FROM espacios WHERE codigo='A1'),1,DATE_SUB(NOW(),INTERVAL 1 DAY),NOW(),3500,'PAGADO'),
    ('TCK-1002','BB222BB',1,(SELECT id FROM espacios WHERE codigo='A2'),1,DATE_SUB(NOW(),INTERVAL 3 DAY),DATE_SUB(NOW(),INTERVAL 3 DAY),4500,'PAGADO'),
    ('TCK-1003','CC333CC',2,(SELECT id FROM espacios WHERE codigo='M2'),2,DATE_SUB(NOW(),INTERVAL 2 DAY),DATE_SUB(NOW(),INTERVAL 2 DAY),1200,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT id,2,monto_total,hora_salida,'COMPLETADO' FROM tickets WHERE estado='PAGADO';

-- =========================
-- ABONOS VENCIDOS / ACTIVOS
-- =========================

INSERT INTO abonos_mensuales (usuario_id,espacio_id,tipo_vehiculo_id,tarifa_id,patente,fecha_inicio,fecha_fin,estado)
VALUES
    (501,(SELECT id FROM espacios WHERE codigo='A5'),1,1,'ZZ111ZZ',DATE_SUB(CURDATE(),INTERVAL 40 DAY),DATE_SUB(CURDATE(),INTERVAL 10 DAY),'VENCIDO'),
    (502,(SELECT id FROM espacios WHERE codigo='A6'),1,1,'YY222YY',DATE_SUB(CURDATE(),INTERVAL 10 DAY),DATE_ADD(CURDATE(),INTERVAL 20 DAY),'ACTIVO');

-- =========================
-- RESERVAS
-- =========================

INSERT INTO reservas (usuario_id,espacio_id,tipo_vehiculo_id,patente,fecha_inicio,fecha_fin,estado)
VALUES
    (601,(SELECT id FROM espacios WHERE codigo='A3'),1,'AA123BB',
     DATE_ADD(NOW(),INTERVAL 1 HOUR),
     DATE_ADD(NOW(),INTERVAL 3 HOUR),'ACTIVA'),

    (602,(SELECT id FROM espacios WHERE codigo='C3'),3,'AC345DE',
     DATE_ADD(NOW(),INTERVAL 1 DAY),
     NOW() + INTERVAL 1 DAY + INTERVAL 2 HOUR,
     'ACTIVA');
-- =====================================================================
-- ✅ DATOS PARA REPORTES (Ocupación / Ingresos / Abonos / Franjas)
-- =====================================================================

-- TICKETS PAGOS (últimos días para ingresos + gráficos)
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id, hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('TCK-9001','AAA111',1,(SELECT id FROM espacios WHERE codigo='A1'),1,
     DATE_SUB(NOW(), INTERVAL 1 DAY),
     DATE_SUB(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL 2 HOUR),
     3000,'PAGADO'),

    ('TCK-9002','BBB222',1,(SELECT id FROM espacios WHERE codigo='A2'),1,
     DATE_SUB(NOW(), INTERVAL 2 DAY),
     DATE_SUB(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL 3 HOUR),
     4500,'PAGADO'),

    ('TCK-9003','CCC333',2,(SELECT id FROM espacios WHERE codigo='M2'),2,
     DATE_SUB(NOW(), INTERVAL 3 DAY),
     DATE_SUB(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL 1 HOUR),
     1200,'PAGADO');

INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT id, 2, monto_total, hora_salida, 'COMPLETADO'
FROM tickets
WHERE codigo_unico IN ('TCK-9001','TCK-9002','TCK-9003');


-- TICKET ACTIVO (para ocupación actual)
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id, hora_entrada, estado)
VALUES
    ('TCK-ACTIVO-001','DDD444',1,(SELECT id FROM espacios WHERE codigo='A3'),1,
     DATE_SUB(NOW(), INTERVAL 30 MINUTE),
     'ACTIVO');

UPDATE espacios SET estado='OCUPADO' WHERE codigo='A3';


-- ABONOS VENCIDOS (para KPI Abonos)
INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id, patente, fecha_inicio, fecha_fin, estado)
VALUES
    (501,(SELECT id FROM espacios WHERE codigo='A5'),1,1,'EE111EE',DATE_SUB(CURDATE(), INTERVAL 45 DAY),DATE_SUB(CURDATE(), INTERVAL 5 DAY),'VENCIDO'),
    (502,(SELECT id FROM espacios WHERE codigo='A6'),1,1,'FF222FF',DATE_SUB(CURDATE(), INTERVAL 60 DAY),DATE_SUB(CURDATE(), INTERVAL 10 DAY),'VENCIDO');


-- RESERVA ACTIVA (para gráfico de franjas horarias)
INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES
    (601,(SELECT id FROM espacios WHERE codigo='A4'),1,'GG333GG',
     NOW(),
     DATE_ADD(NOW(), INTERVAL 2 HOUR),
     'ACTIVA');

UPDATE espacios SET estado='RESERVADO' WHERE codigo='A4';
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('C', n), 'LIBRE', 3
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
      SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) AS numbers;

