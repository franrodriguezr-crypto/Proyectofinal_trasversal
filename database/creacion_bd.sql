
CREATE DATABASE IF NOT EXISTS tecnorescate;

USE tecnorescate;




CREATE TABLE solicitante (
                             codigo VARCHAR(8) PRIMARY KEY,
                             nombre VARCHAR(100) NOT NULL,
                             correo VARCHAR(150) NOT NULL
);




CREATE TABLE OrdenRecuperacion (
                                   codigo VARCHAR(8) PRIMARY KEY,
                                   descripcion VARCHAR(500) NOT NULL,
                                   cantidad_equipos INT NOT NULL,
                                   estado VARCHAR(15) DEFAULT 'Pendiente' NOT NULL,
                                   tipo VARCHAR(25) NOT NULL,
                                   solicitante_codigo VARCHAR(8) NOT NULL
);




CREATE TABLE recuperacion_memoria (
                                      codigo VARCHAR(8) PRIMARY KEY,
                                      medio VARCHAR(30) NOT NULL,
                                      entrega VARCHAR(20) NOT NULL
);




CREATE TABLE recuperacion_disco (
                                    codigo VARCHAR(8) PRIMARY KEY,
                                    gigabytes INT NOT NULL,
                                    prioridad VARCHAR(30) NOT NULL
);



ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT fk_solicitante
        FOREIGN KEY (solicitante_codigo)
            REFERENCES solicitante(codigo);




ALTER TABLE recuperacion_memoria
    ADD CONSTRAINT fk_memoria_orden
        FOREIGN KEY (codigo)
            REFERENCES OrdenRecuperacion(codigo);




ALTER TABLE recuperacion_disco
    ADD CONSTRAINT fk_disco_orden
        FOREIGN KEY (codigo)
            REFERENCES OrdenRecuperacion(codigo);




ALTER TABLE solicitante
    ADD CONSTRAINT ck_codigo_solicitante
        CHECK (codigo REGEXP '^ENT-[0-9]{4}$');




ALTER TABLE solicitante
    ADD CONSTRAINT ck_nombre_no_vacio
        CHECK (TRIM(nombre) <> '');




ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT ck_codigo_orden
        CHECK (codigo REGEXP '^REC-[0-9]{4}$');




ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT ck_descripcion_no_vacia
        CHECK (TRIM(descripcion) <> '');




ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT ck_cantidad_equipos
        CHECK (cantidad_equipos BETWEEN 1 AND 100);




ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT ck_estado
        CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'));




ALTER TABLE OrdenRecuperacion
    ADD CONSTRAINT ck_tipo
        CHECK (tipo IN ('RecuperacionDisco', 'RecuperacionMemoria'));




ALTER TABLE recuperacion_memoria
    ADD CONSTRAINT ck_medio
        CHECK (medio IN ('USB', 'SD'));




ALTER TABLE recuperacion_memoria
    ADD CONSTRAINT ck_entrega
        CHECK (entrega IN ('Digital', 'Copia física'));



ALTER TABLE recuperacion_disco
    ADD CONSTRAINT ck_gigabytes
        CHECK (gigabytes BETWEEN 1 AND 500);




ALTER TABLE recuperacion_disco
    ADD CONSTRAINT ck_prioridad
        CHECK (prioridad IN ('Normal', 'Urgente'));




INSERT INTO solicitante (codigo, nombre, correo)
VALUES ('ENT-0001', 'Carlos Perez', 'carlos@tecnorescate.cl');

INSERT INTO solicitante (codigo, nombre, correo)
VALUES ('ENT-0002', 'Camila Torres', 'camila@tecnorescate.cl');




START TRANSACTION;

INSERT INTO OrdenRecuperacion
(codigo, descripcion, cantidad_equipos, tipo, solicitante_codigo)
VALUES
    ('REC-0001', 'Recuperacion de disco dañado',
     2, 'RecuperacionDisco', 'ENT-0001');

INSERT INTO recuperacion_disco
(codigo, gigabytes, prioridad)
VALUES ('REC-0001', 10, 'Urgente');

COMMIT;




START TRANSACTION;

INSERT INTO OrdenRecuperacion
(codigo, descripcion, cantidad_equipos, tipo, solicitante_codigo)
VALUES
    ('REC-0002', 'Recuperacion de tarjeta SD',
     3, 'RecuperacionMemoria', 'ENT-0002');

INSERT INTO recuperacion_memoria
(codigo, medio, entrega)
VALUES ('REC-0002', 'SD', 'Copia física');

COMMIT;



SHOW TABLES;




SHOW CREATE TABLE solicitante;
SHOW CREATE TABLE OrdenRecuperacion;
SHOW CREATE TABLE recuperacion_memoria;
SHOW CREATE TABLE recuperacion_disco;




SELECT * FROM solicitante;
SELECT * FROM OrdenRecuperacion;
SELECT * FROM recuperacion_memoria;
SELECT * FROM recuperacion_disco;



