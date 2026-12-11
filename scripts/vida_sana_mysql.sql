DROP DATABASE IF EXISTS vida_sana;
CREATE DATABASE vida_sana CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE vida_sana;

CREATE TABLE prevision (
    id_prevision  INT          NOT NULL,
    nombre        VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_prevision PRIMARY KEY (id_prevision),
    CONSTRAINT uq_prevision_nombre UNIQUE (nombre)
);

CREATE TABLE publico_medico (
    id_publico    INT          NOT NULL,
    nombre        VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_publico_medico PRIMARY KEY (id_publico),
    CONSTRAINT uq_publico_medico_nombre UNIQUE (nombre)
);

CREATE TABLE tipo_atencion (
    id_tipo       INT          NOT NULL,
    nombre        VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_atencion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_atencion_nombre UNIQUE (nombre)
);

CREATE TABLE estado_atencion (
    id_estado     INT          NOT NULL,
    nombre        VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_estado_atencion PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_atencion_nombre UNIQUE (nombre)
);

CREATE TABLE paciente (
    id                INT           NOT NULL AUTO_INCREMENT,
    rut               VARCHAR(12)   NOT NULL,
    nombre            VARCHAR(100)  NOT NULL,
    fecha_nacimiento  DATE          NOT NULL,
    id_prevision      INT           NOT NULL,
    telefono          VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uq_paciente_rut UNIQUE (rut),
    CONSTRAINT fk_paciente_prevision FOREIGN KEY (id_prevision) REFERENCES prevision (id_prevision)
);

CREATE TABLE medico (
    id            INT           NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(100)  NOT NULL,
    especialidad  VARCHAR(60)   NOT NULL,
    id_publico    INT           NOT NULL,
    CONSTRAINT pk_medico PRIMARY KEY (id),
    CONSTRAINT fk_medico_publico FOREIGN KEY (id_publico) REFERENCES publico_medico (id_publico)
);

CREATE TABLE atencion (
    id                 INT            NOT NULL AUTO_INCREMENT,
    id_paciente        INT            NOT NULL,
    id_medico          INT            NOT NULL,
    id_tipo            INT            NOT NULL,
    id_estado          INT            NOT NULL,
    fecha_hora         DATETIME       NOT NULL,
    motivo             VARCHAR(200)   NOT NULL,
    control_nino_sano  BOOLEAN        NULL,
    requiere_vacuna    BOOLEAN        NULL,
    requiere_examen    BOOLEAN        NULL,
    es_urgencia        BOOLEAN        NULL,
    CONSTRAINT pk_atencion PRIMARY KEY (id),
    CONSTRAINT fk_atencion_paciente FOREIGN KEY (id_paciente) REFERENCES paciente (id),
    CONSTRAINT fk_atencion_medico FOREIGN KEY (id_medico) REFERENCES medico (id),
    CONSTRAINT fk_atencion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_atencion (id_tipo),
    CONSTRAINT fk_atencion_estado FOREIGN KEY (id_estado) REFERENCES estado_atencion (id_estado)
);

INSERT INTO prevision (id_prevision, nombre) VALUES (1, 'Fonasa');
INSERT INTO prevision (id_prevision, nombre) VALUES (2, 'Isapre');
INSERT INTO prevision (id_prevision, nombre) VALUES (3, 'Particular');

INSERT INTO publico_medico (id_publico, nombre) VALUES (1, 'Adultos');
INSERT INTO publico_medico (id_publico, nombre) VALUES (2, 'Pediatría');
INSERT INTO publico_medico (id_publico, nombre) VALUES (3, 'Ambos');

INSERT INTO tipo_atencion (id_tipo, nombre) VALUES (1, 'Pediátrica');
INSERT INTO tipo_atencion (id_tipo, nombre) VALUES (2, 'Adulto');

INSERT INTO estado_atencion (id_estado, nombre) VALUES (1, 'Agendada');
INSERT INTO estado_atencion (id_estado, nombre) VALUES (2, 'Realizada');
INSERT INTO estado_atencion (id_estado, nombre) VALUES (3, 'Cancelada');

INSERT INTO medico (nombre, especialidad, id_publico) VALUES ('Dra. Ana Pérez', 'Pediatría', 2);
INSERT INTO medico (nombre, especialidad, id_publico) VALUES ('Dr. Luis Herrera', 'Medicina interna', 1);
INSERT INTO medico (nombre, especialidad, id_publico) VALUES ('Dra. Camila Díaz', 'Medicina familiar', 3);
