CREATE DATABASE IF NOT EXISTS vintage_records CHARACTER SET utf8mb4;
USE vintage_records;

CREATE TABLE tipo_media (
    id_tipo INT PRIMARY KEY,
    nombre_tipo VARCHAR(20) NOT NULL
);

INSERT INTO tipo_media (id_tipo, nombre_tipo) VALUES (1, 'Película'), (2, 'Juego');

CREATE TABLE media (
    id INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(100) NOT NULL,
    anio INT NOT NULL,
    caja_original BOOLEAN NOT NULL,
    precio_costo INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    id_tipo INT NOT NULL,
    director VARCHAR(100),
    duracion INT,
    plataforma VARCHAR(30),
    multijugador BOOLEAN,
    FOREIGN KEY (id_tipo) REFERENCES tipo_media (id_tipo)
) AUTO_INCREMENT = 10000;
