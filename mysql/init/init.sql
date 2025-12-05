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
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);


-- Roles
INSERT INTO roles (nombre) VALUES ('ADMIN'), ('OPERADOR'), ('CLIENTE');

-- Usuario admin
INSERT INTO usuarios (nombre, email, password, rol_id, activo)
VALUES ('admin', 'admin@ladoctaparking.com', '$2a$10$2bdMWarsOtZ4MGaI4JOyV.V5VB7qHPtAiwjIAAcYz7NsgHxLKI6eS', 1, true);
-- Usuario empleado
INSERT INTO usuarios (nombre, email, password, rol_id, activo)
VALUES ('empleado', 'empleado@ladoctaparking.com', '$2a$10$2bdMWarsOtZ4MGaI4JOyV.V5VB7qHPtAiwjIAAcYz7NsgHxLKI6eS', 2, true);

-- Cliente de prueba
INSERT INTO usuarios (nombre, email, password, rol_id, activo)
VALUES ('Cliente Test', 'cliente.test@example.com', '$2a$10$e0NRH6r7Z5KcT1jz0wYf3O2hQGqvW6r0zq7kQ0G7lF6bK9P1Yv7qK', 3, true);

-- Empleado de prueba
INSERT INTO usuarios (nombre, email, password, rol_id, activo)
VALUES ('Empleado Test', 'empleado.test@example.com', '$2a$10$e0NRH6r7Z5KcT1jz0wYf3O2hQGqvW6r0zq7kQ0G7lF6bK9P1Yv7qK', 2, true);
CREATE TABLE password_reset_tokens (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       token VARCHAR(100) NOT NULL UNIQUE,
                                       user_id BIGINT NOT NULL,
                                       expiration DATETIME NOT NULL,
                                       used BOOLEAN NOT NULL DEFAULT FALSE,
                                       CONSTRAINT fk_password_reset_user FOREIGN KEY (user_id)
                                           REFERENCES users(id)
                                           ON DELETE CASCADE
);
