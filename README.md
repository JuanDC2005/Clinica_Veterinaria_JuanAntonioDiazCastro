# Clínica veterinaria

Proyecto Maven (Java 27) para gestionar las mascotas de una clínica veterinaria y sus visitas.
Los datos se leen de `mascotas.json`, se genera la agenda de un día en un fichero de texto,
se importan a MySQL con JDBC y se consultan y corrigen con Hibernate.

## Estructura

- `models/MascotaRecord`, `models/VisitaRecord`: records para leer el JSON.
- `models/Mascota`, `models/Visita`: entidades de Hibernate. Relación bidireccional 1 a N
  (`Visita` es el lado propietario, con la columna `mascota_id`).
- `services/FicherosService`: lee el JSON con Jackson y escribe la agenda.
- `services/JdbcService`: acceso a la base de datos con JDBC; su conexión la abre con `DriverManager`.
- `services/HibernateService`: acceso a la base de datos con Hibernate; crea su propia `SessionFactory` desde `hibernate.cfg.xml`.
- `Main`: prueba cada historia en orden por consola.
- `src/main/resources/hibernate.cfg.xml`: configuración de Hibernate.

## Base de datos

MySQL en `localhost:3307`, base de datos `veterinaria`. Antes de ejecutar:

1. Ejecutar como `root` el esquema del Anexo A (tablas `mascota` y `visita`).
2. Dar permisos al usuario de la aplicación:
   `GRANT ALL PRIVILEGES ON veterinaria.* TO 'user'@'%';`

La base de datos debe estar vacía al empezar.

## Historias de usuario

| Historia | Servicio |
|---|---|
| H1 `leerMascotas` | FicherosService |
| H2 `generarAgenda` | FicherosService |
| H3 `importarMascotas` | JdbcService |
| H4 `registrarVisita` | JdbcService |
| H5 `facturacionPorMascota` | JdbcService |
| H6 `guardarMascotaConVisitas` | HibernateService |
| H7 `buscarFichaCompleta` | HibernateService |
| H8 `moverVisita` | HibernateService |
| H9 `visitasCaras` | HibernateService |

## Ficheros generados

- `agenda_2026-05-18.txt`: agenda de un día con visitas.
- `agenda_2025-01-01.txt`: agenda de un día sin visitas.
