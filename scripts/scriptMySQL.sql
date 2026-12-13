SET NAMES utf8mb4;
DROP DATABASE IF EXISTS vintage_records;
CREATE DATABASE vintage_records CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vintage_records;


CREATE TABLE tipo_media (
                            id_tipo INT NOT NULL PRIMARY KEY,
                            desc_tipo VARCHAR(20) NOT NULL
);


CREATE TABLE media (
                       id INT NOT NULL AUTO_INCREMENT,
                       titulo varchar(100) NOT NULL,
                       anio INT NOT NULL,
                       caja_original boolean NOT NULL,
                       precio_costo INT NOT NULL,
                       estado VARCHAR(100) NOT NULL,
                       id_tipo INT NOT NULL,
                       director VARCHAR(100),
                       duracion INT,
                       plataforma VARCHAR(100),
                       multijugador boolean,
                       id_encargado INT NOT NULL,
                       CONSTRAINT pk_media PRIMARY KEY (id),
                       CONSTRAINT ck_titulo CHECK (CHAR_LENGTH(TRIM(titulo)) > 0),
                       CONSTRAINT ck_anio CHECK (anio BETWEEN 1900 AND 2009),
                       CONSTRAINT ck_costo CHECK (precio_costo BETWEEN 1000 AND 500000),
                       CONSTRAINT ck_duracion CHECK (duracion BETWEEN 30 AND 600),
                       CONSTRAINT ck_plataforma CHECK (plataforma IN ("NES", "Super Nintendo", "Nintendo 64", "GameCube", "Game Boy",
                                                                      "Sega Genesis", "Dreamcast", "PlayStation", "PlayStation 2", "Xbox", "PC","Otro")),
                       CONSTRAINT ck_estado CHECK (estado IN ("Encargado","Recibido","En restauración","En venta","Vendido"
                           )),
    -- Una película tiene director y duración (y nada de juego); un videojuego, al revés
                       CONSTRAINT ck_coherencia_tipo CHECK (
                           (id_tipo = 1 AND director IS NOT NULL AND CHAR_LENGTH(TRIM(director)) > 0 AND duracion IS NOT NULL
                               AND plataforma IS NULL AND multijugador IS NULL)
                               OR
                           (id_tipo = 2 AND plataforma IS NOT NULL AND multijugador IS NOT NULL
                               AND director IS NULL AND duracion IS NULL))
) auto_increment=10000;

CREATE TABLE encargado (
                           id_encargado INT NOT NULL AUTO_INCREMENT,
                           nombre VARCHAR(100) NOT NULL,
                           apellido VARCHAR(100) NOT NULL,
                           run INT NOT NULL,
                           dv CHAR(1) NOT NULL,
                           correo VARCHAR(150) NOT NULL,
                           PRIMARY KEY (id_encargado),
                           CONSTRAINT ck_encargado_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0 AND CHAR_LENGTH(TRIM(apellido)) > 0),
                           CONSTRAINT ck_encargado_run CHECK (run BETWEEN 1000000 AND 99999999),
                           CONSTRAINT ck_encargado_dv CHECK (dv IN ('0','1','2','3','4','5','6','7','8','9','K')),
                           CONSTRAINT ck_encargado_correo CHECK (correo LIKE '%_@_%._%' AND correo NOT LIKE '% %'),
                           UNIQUE KEY uk_encargado_run (run),
                           UNIQUE KEY uk_encargado_correo (correo),
                           UNIQUE KEY uk_encargado_nombre_apellido (nombre, apellido)
);

ALTER TABLE media add constraint fk_id_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_media(id_tipo);
ALTER TABLE media add constraint fk_id_encargado FOREIGN KEY(id_encargado) REFERENCES encargado (id_encargado);

-- INSERTS. Los inserts de Media son opcionales. Los de tipo_media y encargado son necesarios para la funcionalidad.

-- 1. Tipos de Media
INSERT INTO tipo_media (id_tipo, desc_tipo) VALUES
                                                (1, 'Película'),
                                                (2, 'Videojuego');

-- 2. Encargados (6 registros)
INSERT INTO encargado (id_encargado, nombre, apellido, run, dv, correo) VALUES
                                                                            (1, 'Camila', 'Soto', 18456321, '5', 'camila.soto@vintagerecords.cl'),
                                                                            (2, 'Mateo', 'Rojas', 17890456, '6', 'mateo.rojas@vintagerecords.cl'),
                                                                            (3, 'Valentina', 'Muñoz', 19234567, '7', 'valentina.munoz@vintagerecords.cl'),
                                                                            (4, 'Sebastián', 'Vargas', 16543210, 'K', 'sebastian.vargas@vintagerecords.cl'),
                                                                            (5, 'Francisca', 'Silva', 20123456, '5', 'francisca.silva@vintagerecords.cl'),
                                                                            (6, 'Diego', 'Contreras', 19876543, '0', 'diego.contreras@vintagerecords.cl');

-- 3. Películas (15 registros, id_tipo = 1 | Margen de 2 respecto al límite de 17)
INSERT INTO media (titulo, anio, caja_original, precio_costo, estado, id_tipo, director, duracion, plataforma, multijugador, id_encargado) VALUES
-- Encargado 1 (3 películas + 1 juego = 4 ítems [MÁXIMO])
('Blade Runner', 1982, TRUE, 18000, 'En venta', 1, 'Ridley Scott', 117, NULL, NULL, 1),
('Pulp Fiction', 1994, TRUE, 15000, 'Vendido', 1, 'Quentin Tarantino', 154, NULL, NULL, 1),
('El Padrino', 1972, TRUE, 25000, 'En restauración', 1, 'Francis Ford Coppola', 175, NULL, NULL, 1),

-- Encargado 2 (3 películas + 1 juego = 4 ítems [MÁXIMO])
('Akira', 1988, FALSE, 12000, 'Recibido', 1, 'Katsuhiro Otomo', 124, NULL, NULL, 2),
('Matrix', 1999, TRUE, 14000, 'En venta', 1, 'Lana y Lilly Wachowski', 136, NULL, NULL, 2),
('Volver al Futuro', 1985, TRUE, 16000, 'Encargado', 1, 'Robert Zemeckis', 116, NULL, NULL, 2),

-- Encargado 3 (2 películas + 1 juego = 3 ítems [Margen 1])
('Jurassic Park', 1993, FALSE, 10000, 'En venta', 1, 'Steven Spielberg', 127, NULL, NULL, 3),
('Alien: El Octavo Pasajero', 1979, TRUE, 22000, 'En restauración', 1, 'Ridley Scott', 117, NULL, NULL, 3),

-- Encargado 4 (2 películas + 1 juego = 3 ítems [Margen 1])
('El Viaje de Chihiro', 2001, TRUE, 19000, 'Vendido', 1, 'Hayao Miyazaki', 125, NULL, NULL, 4),
('Terminator 2', 1991, FALSE, 11000, 'Recibido', 1, 'James Cameron', 137, NULL, NULL, 4),

-- Encargado 5 (2 películas + 1 juego = 3 ítems [Margen 1])
('Star Wars: El Imperio Contraataca', 1980, TRUE, 28000, 'En venta', 1, 'Irvin Kershner', 124, NULL, NULL, 5),
('Taxi Driver', 1976, TRUE, 17000, 'Encargado', 1, 'Martin Scorsese', 114, NULL, NULL, 5),

-- Encargado 6 (3 películas + 0 juegos = 3 ítems [Margen 1])
('La Naranja Mecánica', 1971, TRUE, 21000, 'En restauración', 1, 'Stanley Kubrick', 136, NULL, NULL, 6),
('El Club de la Pelea', 1999, FALSE, 13000, 'En venta', 1, 'David Fincher', 139, NULL, NULL, 6),
('Goodfellas', 1990, TRUE, 16000, 'Vendido', 1, 'Martin Scorsese', 146, NULL, NULL, 6);

-- 4. Videojuegos (7 registros, id_tipo = 2 | Margen de 2 respecto al límite de 9)
INSERT INTO media (titulo, anio, caja_original, precio_costo, estado, id_tipo, director, duracion, plataforma, multijugador, id_encargado) VALUES
                                                                                                                                               ('Super Mario World', 1990, TRUE, 35000, 'En venta', 2, NULL, NULL, 'Super Nintendo', TRUE, 1),
                                                                                                                                               ('The Legend of Zelda: Ocarina of Time', 1998, TRUE, 45000, 'En restauración', 2, NULL, NULL, 'Nintendo 64', FALSE, 2),
                                                                                                                                               ('Metal Gear Solid', 1998, TRUE, 30000, 'Vendido', 2, NULL, NULL, 'PlayStation', FALSE, 3),
                                                                                                                                               ('Sonic the Hedgehog 2', 1992, FALSE, 15000, 'Recibido', 2, NULL, NULL, 'Sega Genesis', TRUE, 4),
                                                                                                                                               ('Shadow of the Colossus', 2005, TRUE, 28000, 'En venta', 2, NULL, NULL, 'PlayStation 2', FALSE, 5),
                                                                                                                                               ('Halo: Combat Evolved', 2001, TRUE, 20000, 'En venta', 2, NULL, NULL, 'Xbox', TRUE, 5),
                                                                                                                                               ('Super Smash Bros. Melee', 2001, TRUE, 42000, 'En restauración', 2, NULL, NULL, 'GameCube', TRUE, 6);