SET NAMES utf8mb4;
DROP DATABASE IF EXISTS vintage_records;
CREATE DATABASE vintage_records CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vintage_records;

create database vintage_records;
	use vintage_records;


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
                       CONSTRAINT pk_media PRIMARY KEY (id),
                       CONSTRAINT ck_costo CHECK (precio_costo BETWEEN 0 AND 500000),
                       CONSTRAINT ck_duracion CHECK (duracion BETWEEN 1 and 600),
                       CONSTRAINT ck_plataforma CHECK (plataforma IN ("NES", "Super Nintendo", "Nintendo 64", "GameCube", "Game Boy",
                                                                      "Sega Genesis", "Dreamcast", "PlayStation", "PlayStation 2", "Xbox", "PC","Otro")),
                       CONSTRAINT ck_estado CHECK (estado IN ("Encargado","Recibido","En restauración","En venta","Vendido"
                           ))
) auto_increment=10000;
ALTER TABLE media add constraint fk_id_tipo foreign key(ID_TIPO)references TIPO_MEDIA(id_tipo);



-- =========================================
-- TIPOS DE MEDIA
-- =========================================

INSERT INTO tipo_media (id_tipo, desc_tipo) VALUES
                                                (1, 'Película'),
                                                (2, 'Videojuego');


-- ================OPCIONAL: DATOS DEMO===============
-- 30 PELÍCULAS
-- ID TIPO = 1
-- =========================================

INSERT INTO media
(titulo, anio, caja_original, precio_costo, estado, id_tipo, director, duracion, plataforma, multijugador)
VALUES
    ('The Godfather', 1972, TRUE, 4500, 'Encargado', 1, 'Francis Ford Coppola', 175, NULL, NULL),
    ('The Shawshank Redemption', 1994, TRUE, 5000, 'Encargado', 1, 'Frank Darabont', 142, NULL, NULL),
    ('Pulp Fiction', 1994, FALSE, 3500, 'Encargado', 1, 'Quentin Tarantino', 154, NULL, NULL),

    ('Back to the Future', 1985, TRUE, 4000, 'Recibido', 1, 'Robert Zemeckis', 116, NULL, NULL),
    ('Jurassic Park', 1993, TRUE, 5500, 'Recibido', 1, 'Steven Spielberg', 127, NULL, NULL),
    ('The Matrix', 1999, FALSE, 3000, 'Recibido', 1, 'Lana y Lilly Wachowski', 136, NULL, NULL),
    ('Terminator 2: Judgment Day', 1991, TRUE, 6000, 'Recibido', 1, 'James Cameron', 137, NULL, NULL),

    ('Alien', 1979, TRUE, 4500, 'En restauración', 1, 'Ridley Scott', 117, NULL, NULL),
    ('Blade Runner', 1982, FALSE, 3500, 'En restauración', 1, 'Ridley Scott', 117, NULL, NULL),

    ('Forrest Gump', 1994, TRUE, 4000, 'En venta', 1, 'Robert Zemeckis', 142, NULL, NULL),
    ('Gladiator', 2000, TRUE, 5000, 'En venta', 1, 'Ridley Scott', 155, NULL, NULL),
    ('The Dark Knight', 2008, TRUE, 6500, 'En venta', 1, 'Christopher Nolan', 152, NULL, NULL),
    ('The Lord of the Rings: The Fellowship of the Ring', 2001, TRUE, 7000, 'En venta', 1, 'Peter Jackson', 178, NULL, NULL),
    ('The Lord of the Rings: The Two Towers', 2002, TRUE, 7000, 'En venta', 1, 'Peter Jackson', 179, NULL, NULL),
    ('The Lord of the Rings: The Return of the King', 2003, TRUE, 7500, 'En venta', 1, 'Peter Jackson', 201, NULL, NULL),
    ('Fight Club', 1999, FALSE, 3500, 'En venta', 1, 'David Fincher', 139, NULL, NULL),
    ('Interstellar', 2014, TRUE, 8000, 'En venta', 1, 'Christopher Nolan', 169, NULL, NULL),

    ('The Lion King', 1994, TRUE, 3000, 'Vendido', 1, 'Roger Allers', 88, NULL, NULL),
    ('Titanic', 1997, TRUE, 4500, 'Vendido', 1, 'James Cameron', 195, NULL, NULL),
    ('Saving Private Ryan', 1998, FALSE, 3500, 'Vendido', 1, 'Steven Spielberg', 169, NULL, NULL),
    ('The Silence of the Lambs', 1991, TRUE, 4000, 'Vendido', 1, 'Jonathan Demme', 118, NULL, NULL),
    ('Goodfellas', 1990, TRUE, 4500, 'Vendido', 1, 'Martin Scorsese', 146, NULL, NULL),
    ('The Truman Show', 1998, FALSE, 3000, 'Vendido', 1, 'Peter Weir', 103, NULL, NULL),
    ('Se7en', 1995, TRUE, 4000, 'Vendido', 1, 'David Fincher', 127, NULL, NULL),
    ('Rocky', 1976, TRUE, 2500, 'Vendido', 1, 'John G. Avildsen', 119, NULL, NULL),
    ('The Terminator', 1984, FALSE, 3500, 'Vendido', 1, 'James Cameron', 107, NULL, NULL),
    ('E.T. the Extra-Terrestrial', 1982, TRUE, 3000, 'Vendido', 1, 'Steven Spielberg', 115, NULL, NULL),
    ('The Green Mile', 1999, TRUE, 4000, 'Vendido', 1, 'Frank Darabont', 189, NULL, NULL),
    ('Casablanca', 1942, FALSE, 2000, 'Vendido', 1, 'Michael Curtiz', 102, NULL, NULL),
    ('The Exorcist', 1973, TRUE, 3500, 'Vendido', 1, 'William Friedkin', 122, NULL, NULL);


-- 30 VIDEOJUEGOS
-- ID TIPO = 2

INSERT INTO media
(titulo, anio, caja_original, precio_costo, estado, id_tipo, director, duracion, plataforma, multijugador)
VALUES

    -- Encargado (1)

    ('Super Mario Bros.', 1985, TRUE, 12000, 'Encargado', 2, NULL, NULL, 'NES', FALSE),

    -- Recibido (2)

    ('The Legend of Zelda: Ocarina of Time', 1998, TRUE, 18000, 'Recibido', 2, NULL, NULL, 'Nintendo 64', FALSE),
    ('Sonic the Hedgehog', 1991, FALSE, 9000, 'Recibido', 2, NULL, NULL, 'Sega Genesis', FALSE),

    -- En restauración (2)

    ('Tomb Raider', 1996, TRUE, 15000, 'En restauración', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Tomb Raider II', 1997, FALSE, 13000, 'En restauración', 2, NULL, NULL, 'PlayStation', FALSE),

    -- En venta (4)

    ('Tomb Raider III: Adventures of Lara Croft', 1998, TRUE, 17000, 'En venta', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Tomb Raider: The Last Revelation', 1999, TRUE, 16000, 'En venta', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Pokemon Red', 1996, TRUE, 20000, 'En venta', 2, NULL, NULL, 'Game Boy', FALSE),
    ('Super Mario 64', 1996, TRUE, 18000, 'En venta', 2, NULL, NULL, 'Nintendo 64', FALSE),

    -- Vendidos (21)

    ('Tomb Raider: Chronicles', 2000, TRUE, 14000, 'Vendido', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Tomb Raider: The Angel of Darkness', 2003, FALSE, 12000, 'Vendido', 2, NULL, NULL, 'PlayStation 2', FALSE),
    ('Tomb Raider: Legend', 2006, TRUE, 16000, 'Vendido', 2, NULL, NULL, 'PlayStation 2', FALSE),

    ('Pokemon Blue', 1996, TRUE, 18000, 'Vendido', 2, NULL, NULL, 'Game Boy', FALSE),
    ('Pokemon Yellow', 1998, FALSE, 15000, 'Vendido', 2, NULL, NULL, 'Game Boy', FALSE),
    ('Donkey Kong Country', 1994, TRUE, 12000, 'Vendido', 2, NULL, NULL, 'Super Nintendo', FALSE),
    ('Street Fighter II', 1992, FALSE, 10000, 'Vendido', 2, NULL, NULL, 'Super Nintendo', TRUE),
    ('Mario Kart 64', 1996, TRUE, 20000, 'Vendido', 2, NULL, NULL, 'Nintendo 64', TRUE),
    ('GoldenEye 007', 1997, TRUE, 18000, 'Vendido', 2, NULL, NULL, 'Nintendo 64', TRUE),
    ('The Legend of Zelda: A Link to the Past', 1991, TRUE, 17000, 'Vendido', 2, NULL, NULL, 'Super Nintendo', FALSE),
    ('Metroid Prime', 2002, TRUE, 19000, 'Vendido', 2, NULL, NULL, 'GameCube', FALSE),
    ('Super Smash Bros. Melee', 2001, TRUE, 22000, 'Vendido', 2, NULL, NULL, 'GameCube', TRUE),
    ('Resident Evil 4', 2005, FALSE, 15000, 'Vendido', 2, NULL, NULL, 'GameCube', FALSE),
    ('Sonic Adventure', 1998, TRUE, 16000, 'Vendido', 2, NULL, NULL, 'Dreamcast', FALSE),
    ('Final Fantasy VII', 1997, TRUE, 18000, 'Vendido', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Metal Gear Solid', 1998, TRUE, 17000, 'Vendido', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Crash Bandicoot', 1996, FALSE, 12000, 'Vendido', 2, NULL, NULL, 'PlayStation', FALSE),
    ('Halo: Combat Evolved', 2001, TRUE, 20000, 'Vendido', 2, NULL, NULL, 'Xbox', TRUE),
    ('Half-Life 2', 2004, FALSE, 14000, 'Vendido', 2, NULL, NULL, 'PC', FALSE),
    ('Age of Empires II', 1999, TRUE, 12000, 'Vendido', 2, NULL, NULL, 'PC', TRUE);
