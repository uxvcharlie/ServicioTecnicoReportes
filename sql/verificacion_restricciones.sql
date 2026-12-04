-- =====================================================================
-- Verificación de integridad y restricciones (antes de conectar la app)
-- psql -h localhost -U postgres -d bdservicio_tecnico -f sql/verificacion_restricciones.sql
-- Cada prueba que debe fallar va en su propia transacción con ROLLBACK,
-- así no queda ningún dato de prueba guardado.
-- =====================================================================
\set ON_ERROR_STOP off

\echo '== Conteos =='
SELECT (SELECT COUNT(*) FROM servicios.clientes)         AS clientes,
       (SELECT COUNT(*) FROM servicios.ordenes_servicio) AS ordenes;

\echo '== Órdenes por cliente (incluye clientes sin órdenes) =='
SELECT c.id_cliente, c.nombre, COUNT(o.id_orden) AS ordenes, COALESCE(SUM(o.costo), 0) AS total
FROM servicios.clientes c
LEFT JOIN servicios.ordenes_servicio o ON o.id_cliente = c.id_cliente
GROUP BY c.id_cliente, c.nombre
ORDER BY c.id_cliente;

\echo '== Órdenes por estado =='
SELECT estado, COUNT(*) FROM servicios.ordenes_servicio GROUP BY estado ORDER BY estado;

\echo '== 1. FK: orden con un cliente que no existe (debe fallar) =='
BEGIN;
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (999, 'Prueba', 100, 'Pendiente');
ROLLBACK;

\echo '== 2. UNIQUE: correo repetido (debe fallar) =='
BEGIN;
INSERT INTO servicios.clientes (nombre, telefono, correo)
VALUES ('Duplicado', '0000-0000', 'carlos.pena@correo.com');
ROLLBACK;

\echo '== 3. CHECK: costo negativo (debe fallar) =='
BEGIN;
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (1, 'Prueba', -5, 'Pendiente');
ROLLBACK;

\echo '== 4. CHECK: estado fuera del catálogo (debe fallar) =='
BEGIN;
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (1, 'Prueba', 100, 'Cancelada');
ROLLBACK;

\echo '== 5. NOT NULL: orden sin tipo de servicio (debe fallar) =='
BEGIN;
INSERT INTO servicios.ordenes_servicio (id_cliente, costo, estado)
VALUES (1, 100, 'Pendiente');
ROLLBACK;

\echo '== 6. FK: borrar un cliente que tiene órdenes (debe fallar) =='
BEGIN;
DELETE FROM servicios.clientes WHERE id_cliente = 1;
ROLLBACK;

\echo '== 7. DEFAULT: orden sin fecha toma CURRENT_DATE (debe funcionar) =='
BEGIN;
INSERT INTO servicios.ordenes_servicio (id_cliente, tipo_servicio, costo, estado)
VALUES (1, 'Prueba fecha', 100, 'Pendiente')
RETURNING id_orden, fecha_orden, fecha_orden = CURRENT_DATE AS es_hoy;
ROLLBACK;

\echo '== Conteos después de las pruebas (deben ser los mismos) =='
SELECT (SELECT COUNT(*) FROM servicios.clientes)         AS clientes,
       (SELECT COUNT(*) FROM servicios.ordenes_servicio) AS ordenes;
