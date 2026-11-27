-- =====================================================================
--  init.sql  ·  Se ejecuta automáticamente la PRIMERA vez que arranca
--  el contenedor MySQL (montado en /docker-entrypoint-initdb.d/).
--  Si el volumen ya existe, NO se vuelve a ejecutar.
-- =====================================================================
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
--  DDL
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS autor (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(60)  NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS categoria (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Relación 1:N  (un autor tiene muchos libros)
CREATE TABLE IF NOT EXISTS libro (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    titulo   VARCHAR(200) NOT NULL,
    isbn     VARCHAR(20)  NOT NULL,
    anio     INT          NOT NULL,
    autor_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_libro_isbn UNIQUE (isbn),
    CONSTRAINT fk_libro_autor FOREIGN KEY (autor_id) REFERENCES autor (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Relación N:M  (un libro tiene varias categorías y viceversa)
CREATE TABLE IF NOT EXISTS libro_categoria (
    libro_id     BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    PRIMARY KEY (libro_id, categoria_id),
    CONSTRAINT fk_lc_libro FOREIGN KEY (libro_id) REFERENCES libro (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_lc_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
--  DML (datos de prueba)
-- ---------------------------------------------------------------------
INSERT INTO autor (id, nombre, nacionalidad) VALUES
    (1, 'Gabriel García Márquez', 'Colombiana'),
    (2, 'Isabel Allende',         'Chilena'),
    (3, 'Miguel de Cervantes',    'Española');

INSERT INTO categoria (id, nombre) VALUES
    (1, 'Novela'),
    (2, 'Realismo mágico'),
    (3, 'Clásico'),
    (4, 'Aventuras');

INSERT INTO libro (id, titulo, isbn, anio, autor_id) VALUES
    (1, 'Cien años de soledad',             '978-0-06-088328-7', 1967, 1),
    (2, 'El amor en los tiempos del cólera', '978-0-307-38972-6', 1985, 1),
    (3, 'La casa de los espíritus',          '978-84-9759-401-2', 1982, 2),
    (4, 'Eva Luna',                          '978-84-9759-402-9', 1987, 2),
    (5, 'Don Quijote de la Mancha',          '978-84-376-0494-7', 1605, 3),
    (6, 'Novelas ejemplares',                '978-84-376-0495-4', 1613, 3);

INSERT INTO libro_categoria (libro_id, categoria_id) VALUES
    (1, 1), (1, 2),
    (2, 1),
    (3, 1), (3, 2),
    (4, 1),
    (5, 1), (5, 3), (5, 4),
    (6, 3);
