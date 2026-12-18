-- Base de datos de FitControl
CREATE DATABASE IF NOT EXISTS fitcontrol CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fitcontrol;

CREATE TABLE IF NOT EXISTS socio (
    rut      VARCHAR(10) NOT NULL PRIMARY KEY,
    nombre   VARCHAR(80) NOT NULL,
    telefono VARCHAR(9)  NOT NULL
);

CREATE TABLE IF NOT EXISTS tipo_membresia (
    id_tipo INT         NOT NULL PRIMARY KEY,
    nombre  VARCHAR(40) NOT NULL UNIQUE
);

-- Los id deben coincidir con las constantes de MembresiaDAOMysql
INSERT IGNORE INTO tipo_membresia (id_tipo, nombre) VALUES
    (1, 'Musculación'),
    (2, 'Clases grupales'),
    (3, 'Entrenamiento personal');

CREATE TABLE IF NOT EXISTS membresia (
    codigo         VARCHAR(7)  NOT NULL PRIMARY KEY,
    id_tipo        INT         NOT NULL,
    rut_socio      VARCHAR(10) NOT NULL,
    duracion_meses INT         NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    horario        VARCHAR(20) NULL,
    casillero      BOOLEAN     NULL,
    disciplina     VARCHAR(20) NULL,
    clases_semana  INT         NULL,
    sesiones_mes   INT         NULL,
    nivel          VARCHAR(20) NULL,
    CONSTRAINT fk_membresia_tipo  FOREIGN KEY (id_tipo)   REFERENCES tipo_membresia (id_tipo),
    CONSTRAINT fk_membresia_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut)
);
