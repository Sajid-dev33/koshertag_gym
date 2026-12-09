CREATE DATABASE IF NOT EXISTS koshertag_gym
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE koshertag_gym;

DROP TABLE IF EXISTS cliente_estudiante;
DROP TABLE IF EXISTS cliente_estandar;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS entrenador;


CREATE TABLE entrenador (
    codigo_entrenador VARCHAR(6)  NOT NULL,
    rut               VARCHAR(10) NOT NULL,
    nombre            VARCHAR(30) NOT NULL,
    intensidad        VARCHAR(5)  NOT NULL,
    CONSTRAINT pk_entrenador PRIMARY KEY (codigo_entrenador),
    CONSTRAINT uq_entrenador_rut UNIQUE (rut),
    CONSTRAINT ck_entrenador_codigo CHECK (codigo_entrenador REGEXP '^ENT[0-9]{3}$'),
    CONSTRAINT ck_entrenador_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_entrenador_nombre CHECK (CHAR_LENGTH(nombre) BETWEEN 3 AND 30),
    CONSTRAINT ck_entrenador_intensidad CHECK (intensidad IN ('Bajo', 'Medio', 'Alto'))
) ENGINE = InnoDB;


CREATE TABLE cliente (
    rut               VARCHAR(10)      NOT NULL,
    nombre            VARCHAR(60)      NOT NULL,
    edad              TINYINT UNSIGNED NOT NULL,
    peso              DECIMAL(5,2)     NOT NULL,
    fecha_inicio      DATE             NOT NULL,
    fecha_caducidad   DATE GENERATED ALWAYS AS (DATE_ADD(fecha_inicio, INTERVAL 10 MONTH)) STORED,
    estado            VARCHAR(10)      NOT NULL DEFAULT 'Registrado',
    tipo              VARCHAR(10)      NOT NULL,
    codigo_entrenador VARCHAR(6)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_cliente_nombre CHECK (CHAR_LENGTH(nombre) BETWEEN 3 AND 60),
    CONSTRAINT ck_cliente_edad CHECK (edad BETWEEN 13 AND 99),
    CONSTRAINT ck_cliente_peso CHECK (peso BETWEEN 30 AND 150),
    CONSTRAINT ck_cliente_estado CHECK (estado IN ('Registrado', 'Activo', 'Inactivo')),
    CONSTRAINT ck_cliente_tipo CHECK (tipo IN ('Estándar', 'Estudiante')),
    CONSTRAINT fk_cliente_entrenador FOREIGN KEY (codigo_entrenador)
        REFERENCES entrenador (codigo_entrenador)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;


CREATE INDEX idx_cliente_tipo_estado ON cliente (tipo, estado);


CREATE TABLE cliente_estandar (
    rut                 VARCHAR(10) NOT NULL,
    nivel_intensidad    VARCHAR(5)  NOT NULL,
    plan_suplementacion BOOLEAN     NOT NULL,
    CONSTRAINT pk_cliente_estandar PRIMARY KEY (rut),
    CONSTRAINT ck_estandar_intensidad CHECK (nivel_intensidad IN ('Bajo', 'Medio', 'Alto')),
    CONSTRAINT fk_estandar_cliente FOREIGN KEY (rut)
        REFERENCES cliente (rut)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;


CREATE TABLE cliente_estudiante (
    rut                VARCHAR(10) NOT NULL,
    certificado_alumno BOOLEAN     NOT NULL,
    bloque_horario     VARCHAR(6)  NOT NULL,
    CONSTRAINT pk_cliente_estudiante PRIMARY KEY (rut),
    CONSTRAINT ck_estudiante_certificado CHECK (certificado_alumno = 1),
    CONSTRAINT ck_estudiante_bloque CHECK (bloque_horario IN ('Mañana', 'Tarde', 'Noche')),
    CONSTRAINT fk_estudiante_cliente FOREIGN KEY (rut)
        REFERENCES cliente (rut)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE = InnoDB;


INSERT INTO entrenador (codigo_entrenador, rut, nombre, intensidad) VALUES
    ('ENT001', '12345678-5', 'Carla Rojas Soto', 'Alto'),
    ('ENT002', '9876543-3',  'Marco Vera Pino',  'Medio'),
    ('ENT003', '11111111-1', 'Ana Lagos Mena',   'Bajo');

INSERT INTO cliente (rut, nombre, edad, peso, fecha_inicio, estado, tipo, codigo_entrenador) VALUES
    ('20123456-5', 'Valentina Muñoz Araya', 24, 62.50, '2026-10-05', 'Registrado', 'Estándar',   'ENT001'),
    ('19876543-0', 'Diego Fuentes Lara',    31, 84.00, '2026-09-01', 'Activo',     'Estándar',   'ENT002'),
    ('21345678-4', 'Camila Soto Reyes',     19, 55.30, '2026-11-02', 'Activo',     'Estudiante', 'ENT001'),
    ('18765432-7', 'Matías Pizarro Vidal',  17, 70.00, '2026-08-15', 'Inactivo',   'Estudiante', 'ENT003');

INSERT INTO cliente_estandar (rut, nivel_intensidad, plan_suplementacion) VALUES
    ('20123456-5', 'Medio', 1),
    ('19876543-0', 'Alto',  0);

INSERT INTO cliente_estudiante (rut, certificado_alumno, bloque_horario) VALUES
    ('21345678-4', 1, 'Tarde'),
    ('18765432-7', 1, 'Mañana');


