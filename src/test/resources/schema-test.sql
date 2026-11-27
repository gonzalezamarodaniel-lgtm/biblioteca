-- Esquema para los tests de integración del DAO (H2 en modo MySQL).
-- Es equivalente al DDL de db/init.sql; se recrea antes de cada test.
DROP TABLE IF EXISTS libro_categoria;
DROP TABLE IF EXISTS libro;
DROP TABLE IF EXISTS categoria;
DROP TABLE IF EXISTS autor;

CREATE TABLE autor (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(60)  NULL,
    PRIMARY KEY (id)
);

CREATE TABLE categoria (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE libro (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    titulo   VARCHAR(200) NOT NULL,
    isbn     VARCHAR(20)  NOT NULL,
    anio     INT          NOT NULL,
    autor_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_libro_isbn UNIQUE (isbn),
    CONSTRAINT fk_libro_autor FOREIGN KEY (autor_id) REFERENCES autor (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE libro_categoria (
    libro_id     BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    PRIMARY KEY (libro_id, categoria_id),
    CONSTRAINT fk_lc_libro FOREIGN KEY (libro_id) REFERENCES libro (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_lc_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
        ON DELETE CASCADE ON UPDATE CASCADE
);
