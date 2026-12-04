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

-- ---------------------------------------------------------------------
-- Parte 3. Datos de prueba
-- 6 clientes (el 6 no tiene órdenes) y 18 órdenes
-- ---------------------------------------------------------------------
INSERT INTO servicios.clientes (nombre, telefono, correo) VALUES
    ('María José Gutiérrez', '8845-1203', 'mariajose.gutierrez@correo.com'),  -- 1
    ('Carlos Peña Rivas',    '8712-5590', 'carlos.pena@correo.com'),          -- 2
    ('Ana Lucía Martínez',   '5781-3346', 'analucia.martinez@correo.com'),    -- 3
    ('Jorge Ñamendi López',  '8456-7712', 'jorge.namendi@correo.com'),        -- 4
    ('Sofía Hernández',      '8320-9981', 'sofia.hernandez@correo.com'),      -- 5
    ('Roberto Castillo',     '7654-2210', 'roberto.castillo@correo.com');     -- 6 (sin órdenes)

INSERT INTO servicios.ordenes_servicio (id_cliente, fecha_orden, tipo_servicio, costo, estado) VALUES
    (1, '2026-09-02', 'Diagnóstico de laptop',                  250.00, 'Finalizada'),
    (2, '2026-09-05', 'Mantenimiento preventivo de PC',         600.00, 'Finalizada'),
    (1, '2026-09-18', 'Cambio de pantalla',                    3200.00, 'Finalizada'),
    (3, '2026-09-25', 'Instalación de sistema operativo',       450.00, 'Finalizada'),
    (4, '2026-10-01', 'Reparación de fuente de poder',         1150.50, 'Finalizada'),
    (2, '2026-10-08', 'Limpieza interna y cambio de pasta',     500.00, 'Finalizada'),
    (5, '2026-10-14', 'Recuperación de datos',                 2800.00, 'En proceso'),
    (1, '2026-10-20', 'Ampliación de memoria RAM',             1850.75, 'Finalizada'),
    (3, '2026-10-27', 'Configuración de red doméstica',         700.00, 'En proceso'),
    (2, '2026-11-03', 'Cambio de disco duro a SSD',            2400.00, 'En proceso'),
    (4, '2026-11-10', 'Diagnóstico de impresora',                 0.00, 'Finalizada'),
    (1, '2026-11-12', 'Reparación de teclado',                  900.00, 'En proceso'),
    (5, '2026-11-17', 'Eliminación de virus',                   550.00, 'Pendiente'),
    (2, '2026-11-20', 'Reparación de bisagras',                1300.00, 'Pendiente'),
    (3, '2026-11-24', 'Actualización de BIOS',                  350.00, 'Pendiente'),
    (4, '2026-11-28', 'Mantenimiento de servidor',             4500.00, 'Pendiente'),
    (1, '2026-12-01', 'Respaldo en la nube',                    400.00, 'Pendiente'),
    (2, '2026-12-03', 'Instalación de antivirus',               300.00, 'Pendiente');
