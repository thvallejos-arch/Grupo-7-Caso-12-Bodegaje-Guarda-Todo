CREATE DATABASE IF NOT EXISTS guardatodo;
USE guardatodo;
CREATE TABLE cliente (rut VARCHAR(12) PRIMARY KEY, nombre VARCHAR(100) NOT NULL, telefono CHAR(9) NOT NULL);
CREATE TABLE arriendo (
  codigo CHAR(7) PRIMARY KEY, tipo VARCHAR(12) NOT NULL, rut_cliente VARCHAR(12) NOT NULL,
  fecha_inicio DATE NOT NULL, meses INT NOT NULL, estado VARCHAR(15) NOT NULL DEFAULT 'RESERVADO',
  metros INT, climatizada BOOLEAN, tamano_pies INT, seguro BOOLEAN,
  FOREIGN KEY (rut_cliente) REFERENCES cliente(rut));
