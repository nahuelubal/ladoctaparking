CREATE TABLE tipo_vehiculos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE tarifas (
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

CREATE TABLE espacios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    estado ENUM('LIBRE', 'OCUPADO', 'RESERVADO', 'MANTENIMIENTO') DEFAULT 'LIBRE',
    tipo_vehiculo_id BIGINT,
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
);

CREATE TABLE vehiculos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patente VARCHAR(20) NOT NULL UNIQUE,
    tipo_vehiculo_id BIGINT NOT NULL,
    usuario_id BIGINT,
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
);

CREATE TABLE tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo_unico VARCHAR(50) NOT NULL UNIQUE,
    patente VARCHAR(20) NOT NULL,
    tipo_vehiculo_id BIGINT,
    espacio_id BIGINT,
    tarifa_id BIGINT,
    hora_entrada DATETIME NOT NULL,
    hora_salida DATETIME,
    monto_total DECIMAL(10,2),
    estado ENUM('ACTIVO', 'PAGADO', 'CANCELADO','PENDIENTE_PAGO') DEFAULT 'ACTIVO',
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id),
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tarifa_id) REFERENCES tarifas(id)
);

CREATE TABLE metodos_pago (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL UNIQUE
);



CREATE TABLE reservas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    espacio_id BIGINT,
    tipo_vehiculo_id BIGINT,
    patente VARCHAR(20) NOT NULL,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NOT NULL,
    estado ENUM('ACTIVA','CANCELADA','FINALIZADA') DEFAULT 'ACTIVA',
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id)
);

CREATE TABLE abonos_mensuales (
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

CREATE TABLE pagos (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       ticket_id BIGINT NULL,
                       abono_id BIGINT NULL,
                       metodo_pago_id BIGINT NOT NULL,
                       monto DECIMAL(10,2) NOT NULL,
                       fecha_pago DATETIME NOT NULL,
                       estado ENUM('PENDIENTE','COMPLETADO','FALLIDO') DEFAULT 'COMPLETADO',
                       FOREIGN KEY (ticket_id) REFERENCES tickets(id),
                       FOREIGN KEY (abono_id) REFERENCES abonos_mensuales(id),
                       FOREIGN KEY (metodo_pago_id) REFERENCES metodos_pago(id)
);
INSERT INTO tipo_vehiculos (nombre)
VALUES
    ('Auto'),
    ('Moto'),
    ('Camioneta');

-- TARIFAS (asociadas a cada tipo de vehículo)
-- Supone IDs: 1=Auto, 2=Moto, 3=Camioneta
INSERT INTO tarifas (tipo_vehiculo_id, monto_por_hora, monto_por_dia, monto_mensual, activo, fecha_inicio)
VALUES
    (1, 1500.00, 8000.00, 7.00, TRUE, NOW()),  -- Auto
    (2, 1000.00, 5000.00, 40000.00, TRUE, NOW()),  -- Moto
    (3, 1800.00, 9000.00, 85000.00, TRUE, NOW()); -- Camioneta



--  MÉTODOS DE PAGO
INSERT INTO metodos_pago (nombre)
VALUES
    ('Efectivo'),
    ('Mercado Pago');
-- ESPACIOS PARA AUTOS
-- ESPACIOS PARA AUTOS
-- ESPACIOS PARA AUTOS
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('A1','OCUPADO',1), ('A2','OCUPADO',1),
                                                            ('A3','RESERVADO',1), ('A4','RESERVADO',1),
                                                            ('A5','LIBRE',1), ('A6','LIBRE',1), ('A7','LIBRE',1), ('A8','LIBRE',1), ('A9','LIBRE',1),
                                                            ('A10','MANTENIMIENTO',1), ('A11','MANTENIMIENTO',1),
                                                            ('A12','LIBRE',1), ('A13','LIBRE',1), ('A14','LIBRE',1), ('A15','LIBRE',1),
                                                            ('A16','OCUPADO',1), ('A17','OCUPADO',1), ('A18','LIBRE',1), ('A19','LIBRE',1), ('A20','LIBRE',1),
                                                            ('A21','RESERVADO',1), ('A22','LIBRE',1), ('A23','LIBRE',1), ('A24','LIBRE',1), ('A25','LIBRE',1),
                                                            ('A26','LIBRE',1), ('A27','LIBRE',1), ('A28','LIBRE',1), ('A29','LIBRE',1), ('A30','LIBRE',1),
                                                            ('A31','LIBRE',1), ('A32','LIBRE',1), ('A33','LIBRE',1), ('A34','LIBRE',1), ('A35','LIBRE',1),
                                                            ('A36','LIBRE',1), ('A37','LIBRE',1), ('A38','LIBRE',1), ('A39','LIBRE',1), ('A40','LIBRE',1),
                                                            ('A41','LIBRE',1), ('A42','LIBRE',1), ('A43','LIBRE',1), ('A44','LIBRE',1), ('A45','LIBRE',1),
                                                            ('A46','LIBRE',1), ('A47','LIBRE',1), ('A48','LIBRE',1), ('A49','LIBRE',1), ('A50','LIBRE',1);

-- ESPACIOS PARA MOTOS
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('M1','LIBRE',2), ('M2','OCUPADO',2), ('M3','OCUPADO',2),
                                                            ('M4','RESERVADO',2), ('M5','LIBRE',2),
                                                            ('M6','LIBRE',2), ('M7','LIBRE',2), ('M8','LIBRE',2), ('M9','LIBRE',2), ('M10','LIBRE',2),
                                                            ('M11','LIBRE',2), ('M12','LIBRE',2), ('M13','LIBRE',2), ('M14','LIBRE',2), ('M15','LIBRE',2),
                                                            ('M16','MANTENIMIENTO',2), ('M17','LIBRE',2), ('M18','LIBRE',2), ('M19','LIBRE',2), ('M20','LIBRE',2);

-- ESPACIOS PARA CAMIONETAS
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id) VALUES
                                                            ('C1','OCUPADO',3), ('C2','LIBRE',3), ('C3','RESERVADO',3),
                                                            ('C4','LIBRE',3), ('C5','LIBRE',3),
                                                            ('C6','LIBRE',3), ('C7','LIBRE',3), ('C8','LIBRE',3), ('C9','LIBRE',3), ('C10','LIBRE',3);

ALTER TABLE tickets ADD COLUMN usuario_id BIGINT NULL;
CREATE TABLE IF NOT EXISTS notificaciones (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              canal VARCHAR(20) NOT NULL,
    destinatario VARCHAR(255) NOT NULL,
    asunto VARCHAR(255) NOT NULL,
    cuerpo LONGTEXT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    usuario_id BIGINT,
    creado_en DATETIME,
    enviado_en DATETIME,
    error TEXT
    );
INSERT INTO notificaciones
(canal, destinatario, asunto, cuerpo, tipo, estado, usuario_id, creado_en, enviado_en)
VALUES
-- Cliente nuevo con abono
('EMAIL', 'marciel.serson@ladoctaparking.com',
 'Bienvenido a LaDoctaParking',
 '<p>Hola Marciel Serson 👋<br>Gracias por registrarte en <b>LaDoctaParking</b>. Ya podés gestionar tus abonos y reservas desde tu panel de cliente.</p>',
 'GENERICA', 'ENVIADA', 101, NOW(), NOW()),

-- Cliente con abono próximo a vencer
('EMAIL', 'camila.garcia@ladoctaparking.com',
 'Tu abono mensual vence pronto',
 '<p>Hola Camila,<br>Te recordamos que tu abono vence en <b>3 días</b>. Renovalo a tiempo para mantener tu espacio reservado sin interrupciones 🚗</p>',
 'ABONO_VENCE', 'ENVIADA', 102, NOW(), NOW()),

-- Cliente con error de pago o envío fallido
('EMAIL', 'lucas.arias@ladoctaparking.com',
 'Error al procesar tu pago',
 '<p>Estimado Lucas,<br>Detectamos un inconveniente con el procesamiento de tu último pago.<br>Por favor, verificá tu método de pago e intentá nuevamente.</p>',
 'GENERICA', 'FALLIDA', 103, NOW(), NULL),

-- Notificación general enviada por el sistema (no un cliente)
('EMAIL', 'soporte@ladoctaparking.com',
 'Verificación diaria del sistema de notificaciones',
 '<p>Informe automático: sistema de notificaciones operativo correctamente.</p>',
 'GENERICA', 'ENVIADA', NULL, NOW(), NOW());

-- ==== RESERVAS DE PRUEBA ====

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES (101, (SELECT id FROM espacios WHERE codigo = 'A3'), (SELECT id FROM tipo_vehiculos WHERE nombre = 'Auto'),
        'AA123BB', DATE_ADD(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), 'ACTIVA');

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES (102, (SELECT id FROM espacios WHERE codigo = 'M4'), (SELECT id FROM tipo_vehiculos WHERE nombre = 'Moto'),
        'AB234CD', DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_ADD(NOW(), INTERVAL 5 HOUR), 'ACTIVA');

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES (103, (SELECT id FROM espacios WHERE codigo = 'C3'), (SELECT id FROM tipo_vehiculos WHERE nombre = 'Camioneta'),
        'AC345DE', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + 2 HOUR), 'ACTIVA');

INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES (101, (SELECT id FROM espacios WHERE codigo = 'A21'), (SELECT id FROM tipo_vehiculos WHERE nombre = 'Auto'),
        'AD456EF', DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL -2 DAY + 3 HOUR), 'CANCELADA');

-- ==== TICKETS DE PRUEBA (últimos 15 días) ====
INSERT INTO tickets (codigo_unico, patente, tipo_vehiculo_id, espacio_id, tarifa_id, hora_entrada, hora_salida, monto_total, estado)
VALUES
    ('TCK-1001', 'AA111AA', 1, (SELECT id FROM espacios WHERE codigo = 'A1'), 1,
     DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY - 2 HOUR), 3000.00, 'PAGADO'),
    ('TCK-1002', 'BB222BB', 1, (SELECT id FROM espacios WHERE codigo = 'A2'), 1,
     DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY - 3 HOUR), 4500.00, 'PAGADO'),
    ('TCK-1003', 'CC333CC', 2, (SELECT id FROM espacios WHERE codigo = 'M2'), 2,
     DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY - 1 HOUR), 1000.00, 'PAGADO'),
    ('TCK-1004', 'DD444DD', 3, (SELECT id FROM espacios WHERE codigo = 'C1'), 3,
     DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), NULL, 'ACTIVO');

-- ==== PAGOS DE TICKETS ====
INSERT INTO pagos (ticket_id, metodo_pago_id, monto, fecha_pago, estado)
SELECT t.id, 2, t.monto_total, t.hora_salida, 'COMPLETADO'
FROM tickets t
WHERE t.estado = 'PAGADO';

-- ==== ABONOS MENSUALES ====
INSERT INTO abonos_mensuales (usuario_id, espacio_id, tipo_vehiculo_id, tarifa_id, patente, fecha_inicio, fecha_fin, estado)
VALUES
    (201, (SELECT id FROM espacios WHERE codigo = 'A5'), 1, 1, 'ZZ111ZZ', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'ACTIVO'),
    (202, (SELECT id FROM espacios WHERE codigo = 'A6'), 1, 1, 'YY222YY', DATE_SUB(CURDATE(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'VENCIDO'),
    (203, (SELECT id FROM espacios WHERE codigo = 'A7'), 2, 2, 'XX333XX', DATE_SUB(CURDATE(), INTERVAL 60 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'VENCIDO');

-- ==== PAGOS DE ABONOS ====
INSERT INTO pagos (abono_id, metodo_pago_id, monto, fecha_pago, estado)
VALUES
    ((SELECT id FROM abonos_mensuales WHERE patente='ZZ111ZZ'), 2, 70000.00, DATE_SUB(NOW(), INTERVAL 15 DAY), 'COMPLETADO'),
    ((SELECT id FROM abonos_mensuales WHERE patente='YY222YY'), 2, 70000.00, DATE_SUB(NOW(), INTERVAL 35 DAY), 'COMPLETADO');

-- ==== RESERVAS DE PRUEBA ====
INSERT INTO reservas (usuario_id, espacio_id, tipo_vehiculo_id, patente, fecha_inicio, fecha_fin, estado)
VALUES
    (301, (SELECT id FROM espacios WHERE codigo = 'A3'), 1, 'AA555BB', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY + 2 HOUR), 'ACTIVA'),
    (302, (SELECT id FROM espacios WHERE codigo = 'A4'), 1, 'AA666BB', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY - 3 HOUR), 'FINALIZADA');

-- ==== ESPACIOS ACTUALES ====
UPDATE espacios SET estado='OCUPADO' WHERE codigo IN ('A1','A2','C1');
UPDATE espacios SET estado='RESERVADO' WHERE codigo IN ('A3','A4');
UPDATE espacios SET estado='LIBRE' WHERE codigo IN ('A5','A6','A7','M5','M6','C4','C5');
