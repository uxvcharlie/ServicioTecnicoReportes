-- =====================================================================
-- Práctica integradora: Gestión de órdenes de servicio técnico
-- Base de datos: bdservicio_tecnico   Schema: servicios
--
-- Cómo ejecutarlo:
--   psql -h localhost -U postgres -f sql/bdservicio_tecnico.sql
--
-- En pgAdmin o DataGrip: crea primero la base con el CREATE DATABASE
-- de la parte 1, conéctate a bdservicio_tecnico y ejecuta desde la
-- parte 2 en adelante (las líneas que empiezan con \ son solo de psql).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Parte 1. Base de datos (solo se crea si no existe)
-- ---------------------------------------------------------------------
SELECT 'CREATE DATABASE bdservicio_tecnico ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'bdservicio_tecnico')
\gexec

\c bdservicio_tecnico

-- ---------------------------------------------------------------------
-- Parte 2. Schema y tablas
-- ---------------------------------------------------------------------
DROP SCHEMA IF EXISTS servicios CASCADE;
CREATE SCHEMA servicios;

CREATE TABLE servicios.clientes (
    id_cliente INTEGER GENERATED ALWAYS AS IDENTITY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20)  NOT NULL,
    correo     VARCHAR(120) NOT NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (id_cliente),
    CONSTRAINT uq_clientes_correo UNIQUE (correo)
);

CREATE TABLE servicios.ordenes_servicio (
    id_orden      INTEGER GENERATED ALWAYS AS IDENTITY,
    id_cliente    INTEGER       NOT NULL,
    fecha_orden   DATE          NOT NULL DEFAULT CURRENT_DATE,
    tipo_servicio VARCHAR(100)  NOT NULL,
    costo         NUMERIC(10,2) NOT NULL,
    estado        VARCHAR(20)   NOT NULL,
    CONSTRAINT pk_ordenes_servicio PRIMARY KEY (id_orden),
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (id_cliente)
        REFERENCES servicios.clientes (id_cliente),
    CONSTRAINT ck_ordenes_costo CHECK (costo >= 0),
    CONSTRAINT ck_ordenes_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))
);

