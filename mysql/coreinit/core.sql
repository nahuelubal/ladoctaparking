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
    ocupado BOOLEAN DEFAULT FALSE,
    reservado BOOLEAN DEFAULT FALSE,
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
    estado ENUM('ACTIVO', 'PAGADO', 'CERRADO', 'CANCELADO') DEFAULT 'ACTIVO',
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id),
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tarifa_id) REFERENCES tarifas(id)
);

CREATE TABLE metodos_pago (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE pagos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    metodo_pago_id BIGINT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_pago DATETIME NOT NULL,
    estado ENUM('PENDIENTE','COMPLETADO','FALLIDO') DEFAULT 'COMPLETADO',
    FOREIGN KEY (ticket_id) REFERENCES tickets(id),
    FOREIGN KEY (metodo_pago_id) REFERENCES metodos_pago(id)
);

CREATE TABLE reservas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    espacio_id BIGINT,
    tipo_vehiculo_id BIGINT,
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
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    estado ENUM('ACTIVO','VENCIDO','CANCELADO') DEFAULT 'ACTIVO',
    FOREIGN KEY (espacio_id) REFERENCES espacios(id),
    FOREIGN KEY (tipo_vehiculo_id) REFERENCES tipo_vehiculos(id),
    FOREIGN KEY (tarifa_id) REFERENCES tarifas(id)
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
    (1, 800.00, 4500.00, 70000.00, TRUE, NOW()),  -- Auto
    (2, 400.00, 2500.00, 40000.00, TRUE, NOW()),  -- Moto
    (3, 1000.00, 5500.00, 85000.00, TRUE, NOW()); -- Camioneta

--  ESPACIOS DISPONIBLES
INSERT INTO espacios (codigo, ocupado, reservado, tipo_vehiculo_id)
VALUES
    ('A1', FALSE, FALSE, 1),  -- Auto
    ('A2', FALSE, FALSE, 1),  -- Auto
    ('M1', FALSE, FALSE, 2),  -- Moto
    ('C1', FALSE, FALSE, 3);  -- Camioneta

--  VEHÍCULO DE PRUEBA (usuario_id=1 como ejemplo)

--  MÉTODOS DE PAGO
INSERT INTO metodos_pago (nombre)
VALUES
    ('Efectivo'),
    ('Mercado Pago');
