# Servicio Técnico · Reportes

Aplicación de escritorio para una empresa de mantenimiento informático. Guarda los clientes y sus órdenes de servicio en PostgreSQL y genera dos reportes con JasperReports desde una pantalla en JavaFX.

Práctica integradora de Programación de Aplicaciones de Escritorio (Evaluación Final, Corte III), Universidad Americana.

![Pantalla principal](evidencias/04_pantalla_principal.png)

## Qué hace

La administración necesita ver todas las órdenes registradas y, por separado, las órdenes de un cliente en particular. La pantalla tiene dos acciones:

1. Generar reporte general: muestra todas las órdenes de servicio sin pedir ningún dato.
2. Generar reporte por cliente: pide el ID del cliente, lo valida, revisa en la base que exista y que tenga órdenes, y genera el reporte solo con sus órdenes.

Cada reporte se abre en el visor de JasperReports y también se guarda como PDF en `reportes-generados/`.

## Tecnologías

| Herramienta | Versión | Para qué se usa |
|---|---|---|
| Java | 21 | Lenguaje |
| JavaFX | 21.0.6 | Pantalla (FXML + CSS) |
| Maven | 3.9 | Dependencias y ejecución |
| PostgreSQL | 18 (probado) | Base de datos |
| Driver JDBC de PostgreSQL | 42.7.13 | `Connection` y `PreparedStatement` |
| JasperReports | 7.0.8 | Compilar, llenar y exportar los reportes |
| Jaspersoft Studio | 7.0.8 | Diseño de los `.jrxml` |

El enunciado dejaba elegir entre Hibernate y JDBC. Usé JDBC porque JasperReports llena los reportes directamente con una `Connection` y la pantalla solo necesita dos consultas propias: buscar el cliente y contar sus órdenes.

## Modelo de datos

Base `bdservicio_tecnico`, schema `servicios`. Un cliente puede tener cero o muchas órdenes y cada orden pertenece a un solo cliente.

```mermaid
erDiagram
    CLIENTES ||--o{ ORDENES_SERVICIO : "solicita"
    CLIENTES {
        INTEGER id_cliente PK "identity"
        VARCHAR nombre "100, NOT NULL"
        VARCHAR telefono "20, NOT NULL"
        VARCHAR correo "120, NOT NULL, UNIQUE"
    }
    ORDENES_SERVICIO {
        INTEGER id_orden PK "identity"
        INTEGER id_cliente FK "NOT NULL"
        DATE fecha_orden "NOT NULL, DEFAULT CURRENT_DATE"
        VARCHAR tipo_servicio "100, NOT NULL"
        NUMERIC costo "10.2, NOT NULL, CHECK mayor o igual a 0"
        VARCHAR estado "20, Pendiente, En proceso o Finalizada"
    }
```

Datos de prueba incluidos en el script:

| ID | Cliente | Órdenes | Total |
|---|---|---|---|
| 1 | María José Gutiérrez | 5 | C$ 6,600.75 |
| 2 | Carlos Peña Rivas | 5 | C$ 5,100.00 |
| 3 | Ana Lucía Martínez | 3 | C$ 1,500.00 |
| 4 | Jorge Ñamendi López | 3 | C$ 5,650.50 |
| 5 | Sofía Hernández | 2 | C$ 3,350.00 |
| 6 | Roberto Castillo | 0 | C$ 0.00 |

En total son 18 órdenes entre septiembre y diciembre de 2026: 8 finalizadas, 4 en proceso y 6 pendientes.

## Organización del proyecto

```
ServicioTecnicoReportes/
├── pom.xml
├── db.properties.example           plantilla de la conexión (la real no se sube)
├── sql/
│   ├── bdservicio_tecnico.sql      base, schema, tablas, restricciones y datos
│   └── verificacion_restricciones.sql
├── src/main/java/
│   ├── module-info.java
│   └── com/uam/serviciotecnico/
│       ├── ServicioTecnicoApplication.java
│       ├── controllers/            ReportesServicioController
│       ├── models/                 Cliente, OrdenServicio
│       ├── dao/                    ConexionBD, ClienteDAO, OrdenServicioDAO
│       └── services/               ReporteService, ClienteNoValidoException
├── src/main/resources/com/uam/serviciotecnico/
│   ├── reportes-servicio.fxml
│   ├── estilos.css
│   └── reports/
│       ├── reporte_general_ordenes.jrxml
│       └── reporte_ordenes_por_cliente.jrxml
└── evidencias/                     capturas, PDF y salidas de las pruebas
```

| Paquete | Responsabilidad |
|---|---|
| `controllers` | Lee el `TextField`, valida el ID, lanza la generación en un `Task` y muestra los `Alert`. |
| `models` | Clases que representan una fila de cada tabla. |
| `dao` | Abre la conexión y hace las consultas con `PreparedStatement`. Todo se cierra con try-with-resources. |
| `services` | Carga el `.jrxml`, lo compila una sola vez, lo llena con la conexión, lo exporta a PDF y abre el visor. |

## Instalación

### Requisitos

- JDK 21
- Maven 3.9 o superior (o el Maven que trae IntelliJ IDEA)
- PostgreSQL corriendo en `localhost:5432`

### 1. Crear la base de datos

```bash
psql -h localhost -U postgres -f sql/bdservicio_tecnico.sql
```

El script crea la base si no existe y vuelve a crear el schema `servicios` cada vez que se ejecuta, así que se puede correr varias veces.

En pgAdmin o DataGrip las líneas que empiezan con `\` no funcionan. Ahí se crea la base a mano (`CREATE DATABASE bdservicio_tecnico;`), se conecta a ella y se ejecuta el script desde la Parte 2.

Para revisar las restricciones antes de usar la aplicación:

```bash
psql -h localhost -U postgres -d bdservicio_tecnico -f sql/verificacion_restricciones.sql
```

Cada prueba que debe fallar va dentro de un `BEGIN ... ROLLBACK`, así que no deja datos guardados.

### 2. Configurar la conexión

Las credenciales no están en el código. La forma más simple es copiar la plantilla como `db.properties` en la raíz del proyecto; ese archivo está en `.gitignore`:

```bash
cp db.properties.example db.properties
```

```properties
db.url=jdbc:postgresql://localhost:5432/bdservicio_tecnico
db.user=postgres
db.password=tu_contraseña
```

También se pueden usar variables de entorno, que tienen prioridad sobre el archivo:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/bdservicio_tecnico
export DB_USER=postgres
export DB_PASSWORD=tu_contraseña
```

Si no se configura nada, la aplicación intenta la base local con el usuario `postgres` y sin contraseña.

### 3. Ejecutar

```bash
mvn clean javafx:run
```

En IntelliJ IDEA: File > Open, elegir la carpeta del proyecto (se reconoce como proyecto Maven) y ejecutar el goal `javafx:run` desde la ventana de Maven.

## Uso

| Acción | Resultado |
|---|---|
| Clic en Generar reporte general | Se abre el reporte con todas las órdenes, sin importar lo que haya escrito en el campo del ID. |
| Escribir un ID y clic en Generar reporte por cliente (o Enter) | Se abre el reporte con las órdenes de ese cliente. |

Mientras se genera un reporte los botones se desactivan y la ventana sigue respondiendo, porque la consulta y el llenado corren fuera del hilo de JavaFX. Abajo de la pantalla aparece la ruta del PDF guardado.

## Reportes

Los dos reportes se diseñaron en Jaspersoft Studio 7.0.8 con la fuente DejaVu Sans. La dependencia `jasperreports-fonts` la incluye dentro del proyecto, así que las tildes y la ñ salen bien en el PDF aunque la computadora no tenga esa fuente instalada.

### Reporte general de órdenes de servicio

`reporte_general_ordenes.jrxml`. No recibe parámetros.

- Columnas: número de orden, cliente, fecha, tipo de servicio, costo y estado.
- Orden: `ORDER BY o.fecha_orden, o.id_orden`.
- Al final: cantidad total de órdenes (`Count`) y suma de costos (`Sum`).

![Reporte general](evidencias/05_reporte_general_con_texto_invalido.png)

### Reporte de órdenes de servicio por cliente

`reporte_ordenes_por_cliente.jrxml`.

| Parámetro | Tipo | Uso |
|---|---|---|
| `P_ID_CLIENTE` | `java.lang.Integer` | Filtra por `id_cliente` |

```sql
WHERE c.id_cliente = $P{P_ID_CLIENTE}
ORDER BY o.fecha_orden, o.id_orden
```

Con `$P{...}` JasperReports arma un `PreparedStatement` y envía el ID como parámetro, sin pegarlo en el texto de la consulta. Desde Java se manda así:

```java
Map<String, Object> parametros = new HashMap<>();
parametros.put("P_ID_CLIENTE", idCliente);
JasperFillManager.fillReport(reporte, parametros, conexion);
```

El encabezado muestra el ID, nombre, teléfono y correo del cliente. Al final aparecen la cantidad de órdenes y la suma de sus costos.

![Reporte por cliente](evidencias/07_reporte_cliente_4.png)

## Validaciones

| Entrada en el campo | Qué muestra la aplicación |
|---|---|
| Vacío o solo espacios | `Alert`: hay que escribir el ID |
| `abc`, `2.5` | `Alert`: el ID debe ser un número entero |
| `0`, `-2` | `Alert`: el ID debe ser un entero positivo |
| `99999999999` | `Alert`: el número es demasiado grande |
| `999` (no existe) | `Alert`: no existe ningún cliente con ese ID |
| `6` (sin órdenes) | `Alert`: el cliente existe pero no tiene órdenes |
| PostgreSQL apagado o datos de conexión malos | `Alert` de error de conexión; la aplicación sigue abierta |
| Falla JasperReports | `Alert` de error al generar el reporte |

| Cliente sin órdenes | ID inexistente | Error de conexión |
|---|---|---|
| ![Sin órdenes](evidencias/08_alerta_cliente_sin_ordenes.png) | ![Inexistente](evidencias/13_alerta_id_inexistente.png) | ![Conexión](evidencias/14_alerta_error_conexion.png) |

## Pruebas y evidencias

Todo está en la carpeta [`evidencias/`](evidencias):

| Archivo | Qué demuestra |
|---|---|
| `01_estructura_tablas.txt` | Columnas, tipos, PK, FK, UNIQUE, CHECK y DEFAULT (`\d` de psql) |
| `02_verificacion_restricciones.txt` | FK, UNIQUE, CHECK de costo y estado, NOT NULL y DEFAULT probados |
| `03_comparacion_pdf_vs_psql.txt` | Los PDF tienen las mismas filas, orden, cantidad y suma que la consulta en psql |
| `04_pantalla_principal.png` | La pantalla con todos sus componentes |
| `05_reporte_general_con_texto_invalido.png` | Reporte general con `abc` escrito en el campo |
| `06_reporte_cliente_1.png`, `07_reporte_cliente_4.png` | Reporte filtrado para dos clientes distintos |
| `08_alerta_cliente_sin_ordenes.png` | Cliente 6, que no tiene órdenes |
| `09` a `12` | Entrada vacía, no numérica, cero y negativa |
| `13_alerta_id_inexistente.png` | ID 999 |
| `14`, `15` | Error de conexión desde los dos botones |
| `16` a `18` (PDF) | Reportes generados por la aplicación |

Resultados de la comparación con psql:

| Reporte | Órdenes | Suma de costos |
|---|---|---|
| General | 18 | C$ 22,201.25 |
| Cliente 1 | 5 | C$ 6,600.75 |
| Cliente 4 | 3 | C$ 5,650.50 |

## Ramas y flujo de trabajo

Trabajé cada parte en su propia rama (`feature/base-de-datos`, `feature/acceso-datos`, `feature/reportes-jasper`, `feature/interfaz-javafx` y `docs/evidencias-y-readme`) y las fui uniendo a `develop`. La versión entregada está en `main`.

## Autor

Carlos Rafael Umaña Vásquez
