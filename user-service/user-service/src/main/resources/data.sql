CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol_id INT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    ultimaSesion DATE,
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);


-- Roles
INSERT INTO roles (nombre) VALUES ('ADMIN'), ('OPERADOR'), ('CLIENTE');

-- Usuario admin
INSERT INTO usuarios (nombre, email, password, rol_id, activo)
VALUES ('Admin', 'admin@ladoctaparking.com', '{bcrypt}admin123', 1, true);