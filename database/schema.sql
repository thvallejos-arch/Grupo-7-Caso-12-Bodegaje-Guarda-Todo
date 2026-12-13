CREATE DATABASE IF NOT EXISTS guarda_todo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE guarda_todo;

CREATE TABLE IF NOT EXISTS clientes (
    id INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    rut VARCHAR(12) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_clientes_rut UNIQUE (rut),
    CONSTRAINT uq_clientes_correo UNIQUE (correo)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS bodegas (
    id INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    superficie_m2 DECIMAL(8, 2) NOT NULL,
    tarifa_base DECIMAL(12, 2) NOT NULL,
    estado ENUM('RESERVADO', 'OCUPADO', 'POR_DESOCUPAR', 'LIBERADO') NOT NULL,
    tipo ENUM('PERSONAL', 'COMERCIAL') NOT NULL,
    detalle_tipo VARCHAR(80) NOT NULL,
    cliente_id INT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_bodegas_codigo UNIQUE (codigo),
    CONSTRAINT chk_bodegas_superficie CHECK (superficie_m2 > 0),
    CONSTRAINT chk_bodegas_tarifa CHECK (tarifa_base > 0),
    CONSTRAINT fk_bodegas_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    INDEX idx_bodegas_cliente (cliente_id)
) ENGINE = InnoDB;

INSERT IGNORE INTO clientes (nombre, rut, telefono, correo) VALUES
    ('Comercial Los Robles', '76.123.456-7', '+56 9 1111 2222', 'contacto@losrobles.cl'),
    ('María González', '12.345.678-5', '+56 9 3333 4444', 'maria.gonzalez@example.cl');

INSERT IGNORE INTO bodegas
    (codigo, descripcion, superficie_m2, tarifa_base, estado, tipo, detalle_tipo, cliente_id)
SELECT 'B-101', 'Bodega personal primer piso', 12.50, 50000, 'OCUPADO', 'PERSONAL', 'Reforzado', id
FROM clientes WHERE rut = '12.345.678-5';

INSERT IGNORE INTO bodegas
    (codigo, descripcion, superficie_m2, tarifa_base, estado, tipo, detalle_tipo, cliente_id)
VALUES ('C-201', 'Bodega comercial con acceso de carga', 32.00, 120000,
        'RESERVADO', 'COMERCIAL', 'Carga', NULL);
