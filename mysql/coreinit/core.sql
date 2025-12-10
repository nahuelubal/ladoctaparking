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
CREATE TABLE IF NOT EXISTS notificaciones (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    canal VARCHAR(20) NOT NULL,
    destinatario VARCHAR(255) NOT NULL,
    asunto VARCHAR(255) NOT NULL,
    cuerpo TEXT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    estado ENUM('ENVIADA', 'PENDIENTE', 'FALLIDA') NOT NULL DEFAULT 'PENDIENTE',
    usuario_id BIGINT NOT NULL,
    creado_en DATETIME NOT NULL,
    enviado_en DATETIME NULL,
    error VARCHAR(500) NULL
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

-- ========================
-- GENERACIÓN CORRECTA DE ESPACIOS
-- ========================

-- 50 Autos A1–A50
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
     ) AS n;

-- 20 Motos M1–M20
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('M', n), 'LIBRE', 2
FROM (
         SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
         SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10 UNION
         SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION SELECT 15 UNION
         SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION SELECT 20
     ) AS n;

-- 10 Camionetas C1–C10
INSERT INTO espacios (codigo, estado, tipo_vehiculo_id)
SELECT CONCAT('C', n), 'LIBRE', 3
FROM (
         SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION
         SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10
     ) AS n;
ALTER TABLE notificaciones
    MODIFY cuerpo TEXT;
ALTER TABLE notificaciones
    MODIFY COLUMN usuario_id BIGINT NULL;
