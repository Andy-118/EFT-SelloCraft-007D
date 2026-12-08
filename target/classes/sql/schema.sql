-- Ejecutar completo en MySQL Workbench / consola antes de iniciar la aplicación.
CREATE DATABASE IF NOT EXISTS sellos_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sellos_db;

DROP TABLE IF EXISTS sello_automatico;
DROP TABLE IF EXISTS sello_manual;
DROP TABLE IF EXISTS orden_sello;
DROP TABLE IF EXISTS comprador;

-- Entidad relacionada (C4)
CREATE TABLE comprador (
    codigo VARCHAR(8)   NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT pk_comprador PRIMARY KEY (codigo),
    CONSTRAINT ck_comprador_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT ck_comprador_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_comprador_correo CHECK (correo REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$')
) ENGINE = InnoDB;

-- Supertipo: atributos comunes (C1)
CREATE TABLE orden_sello (
    codigo           VARCHAR(8)   NOT NULL,
    descripcion      VARCHAR(255) NOT NULL,
    cantidad         INT          NOT NULL,
    estado           ENUM('PENDIENTE','EN_PROCESO','FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
    tipo             ENUM('MANUAL','AUTOMATICO') NOT NULL,
    comprador_codigo VARCHAR(8)   NOT NULL,
    CONSTRAINT pk_orden_sello PRIMARY KEY (codigo),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^SEL-[0-9]{4}$'),
    CONSTRAINT ck_orden_cantidad CHECK (cantidad BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_desc CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT fk_orden_comprador FOREIGN KEY (comprador_codigo) REFERENCES comprador (codigo)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Subtipo 1: atributos propios de SelloManual
CREATE TABLE sello_manual (
    codigo     VARCHAR(8) NOT NULL,
    caracteres INT        NOT NULL,
    material   ENUM('GOMA','POLIMERO') NOT NULL,
    CONSTRAINT pk_sello_manual PRIMARY KEY (codigo),
    CONSTRAINT ck_manual_caracteres CHECK (caracteres BETWEEN 1 AND 500),
    CONSTRAINT fk_manual_orden FOREIGN KEY (codigo) REFERENCES orden_sello (codigo)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- Subtipo 2: atributos propios de SelloAutomatico
CREATE TABLE sello_automatico (
    codigo VARCHAR(8) NOT NULL,
    tamano ENUM('PEQUENO','GRANDE') NOT NULL,
    tinta  ENUM('NEGRA','COLOR')    NOT NULL,
    CONSTRAINT pk_sello_automatico PRIMARY KEY (codigo),
    CONSTRAINT fk_automatico_orden FOREIGN KEY (codigo) REFERENCES orden_sello (codigo)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- Datos ficticios de prueba
INSERT INTO comprador (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Imprenta Los Andes', 'contacto@losandes.test'),
    ('ENT-0002', 'Papelería Valle Verde', 'ventas@valleverde.test'),
    ('ENT-0003', 'Notaría Costa Azul', 'oficina@costaazul.test');

INSERT INTO orden_sello (codigo, descripcion, cantidad, estado, tipo, comprador_codigo) VALUES
    ('SEL-0001', 'Sello de recepción para oficina', 2, 'PENDIENTE',  'MANUAL',     'ENT-0001'),
    ('SEL-0002', 'Sello de facturas con fecha',     3, 'EN_PROCESO', 'AUTOMATICO', 'ENT-0002'),
    ('SEL-0003', 'Sello de firma institucional',    1, 'FINALIZADA', 'MANUAL',     'ENT-0003'),
    ('SEL-0004', 'Sello de despacho express',       4, 'PENDIENTE',  'AUTOMATICO', 'ENT-0001');

INSERT INTO sello_manual (codigo, caracteres, material) VALUES
    ('SEL-0001', 10, 'POLIMERO'),
    ('SEL-0003', 25, 'GOMA');

INSERT INTO sello_automatico (codigo, tamano, tinta) VALUES
    ('SEL-0002', 'GRANDE',  'COLOR'),
    ('SEL-0004', 'PEQUENO', 'NEGRA');
