
CREATE DATABASE IF NOT EXISTS textilsur_db;

USE textilsur_db;

CREATE TABLE cliente (
                         codigo VARCHAR(8) PRIMARY KEY,
                         nombre VARCHAR(100) NOT NULL,
                         correo VARCHAR(100) NOT NULL
);

CREATE TABLE orden_textil (
                              codigo VARCHAR(8) PRIMARY KEY,
                              descripcion VARCHAR(255) NOT NULL,
                              cantidad_prendas INT NOT NULL,
                              estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
                              cliente_codigo VARCHAR(8) NOT NULL,
                              tipo VARCHAR(20) NOT NULL,

                              CONSTRAINT fk_orden_cliente
                                  FOREIGN KEY (cliente_codigo)
                                      REFERENCES cliente(codigo),

                              CONSTRAINT chk_cantidad
                                  CHECK (cantidad_prendas BETWEEN 1 AND 100),

                              CONSTRAINT chk_tipo
                                  CHECK (tipo IN ('BORDADO', 'ESTAMPADO')),


                              CONSTRAINT chk_codigo_orden
                                  CHECK (codigo REGEXP '^TEX-[0-9]{4}$')
    );

ALTER TABLE orden_textil
    ADD CONSTRAINT chk_estado
        CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'));


CREATE TABLE orden_bordado (
                               orden_codigo VARCHAR(8) PRIMARY KEY,
                               puntadas INT NOT NULL,
                               hilo VARCHAR(20) NOT NULL,

                               CONSTRAINT fk_bordado_orden
                                   FOREIGN KEY (orden_codigo)
                                       REFERENCES orden_textil(codigo),

                               CONSTRAINT chk_puntadas
                                   CHECK (puntadas BETWEEN 1 AND 500),

                               CONSTRAINT chk_hilo
                                   CHECK (hilo IN ('Normal', 'Especial'))
);


CREATE TABLE orden_estampado (
                                 orden_codigo VARCHAR(8) PRIMARY KEY,
                                 tamano VARCHAR(20) NOT NULL,
                                 acabado VARCHAR(20) NOT NULL,

                                 CONSTRAINT fk_estampado_orden
                                     FOREIGN KEY (orden_codigo)
                                         REFERENCES orden_textil(codigo),

                                 CONSTRAINT chk_tamano
                                     CHECK (tamano IN ('Pequeño', 'Grande')),

                                 CONSTRAINT chk_acabado
                                     CHECK (acabado IN ('Mate', 'Brillante'))
);


INSERT INTO cliente (codigo, nombre, correo)
VALUES ('ENT-0001', 'Juan Perez', 'juan@gmail.com');


INSERT INTO orden_textil
(codigo, descripcion, cantidad_prendas, estado, cliente_codigo, tipo)
VALUES
    ('TEX-0001', 'Poleras con logo bordado', 10, 'Pendiente', 'ENT-0001', 'BORDADO');

INSERT INTO orden_bordado (orden_codigo, puntadas, hilo)
VALUES ('TEX-0001', 20, 'Normal');


INSERT INTO orden_textil
(codigo, descripcion, cantidad_prendas, estado, cliente_codigo, tipo)
VALUES
    ('TEX-0002', 'Poleras con estampado frontal', 15, 'Pendiente', 'ENT-0001', 'ESTAMPADO');

INSERT INTO orden_estampado (orden_codigo, tamano, acabado)
VALUES ('TEX-0002', 'Grande', 'Brillante');


SELECT
    c.nombre,
    o.codigo,
    o.descripcion,
    o.tipo,
    o.cantidad_prendas,
    o.estado
FROM cliente c
         INNER JOIN orden_textil o
                    ON c.codigo = o.cliente_codigo;


SELECT
    o.codigo,
    o.tipo,
    b.puntadas,
    b.hilo,
    e.tamano,
    e.acabado
FROM orden_textil o
         LEFT JOIN orden_bordado b
                   ON o.codigo = b.orden_codigo
         LEFT JOIN orden_estampado e
                   ON o.codigo = e.orden_codigo;