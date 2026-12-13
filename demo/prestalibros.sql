CREATE DATABASE IF NOT EXISTS prestalibros;
USE prestalibros;

CREATE TABLE socio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    rut VARCHAR(12) NOT NULL UNIQUE,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE material (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    anio INT NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    autor VARCHAR(100),
    paginas INT,
    numero INT,
    mes VARCHAR(20),
    duracion_minutos INT
);

CREATE TABLE prestamo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_socio INT NOT NULL,
    id_material INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion DATE,
    FOREIGN KEY (id_socio) REFERENCES socio(id),
    FOREIGN KEY (id_material) REFERENCES material(id)
);

INSERT INTO material (titulo, anio, tipo, disponible, autor, paginas)
VALUES ('Cien años de soledad', 1967, 'LIBRO', TRUE, 'Gabriel García Márquez', 471);

INSERT INTO material (titulo, anio, tipo, disponible, numero, mes)
VALUES ('National Geographic', 2024, 'REVISTA', TRUE, 12, 'Diciembre');

INSERT INTO material (titulo, anio, tipo, disponible, duracion_minutos)
VALUES ('El Padrino', 1972, 'DVD', TRUE, 175);

INSERT INTO socio (nombre, rut, correo)
VALUES ('Ana Pérez', '12.345.678-9', 'ana@mail.cl');