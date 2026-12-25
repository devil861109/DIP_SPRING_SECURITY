# Paso 6. Usuarios y roles en la base de datos

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Se crean las tablas, las entidades y los repositorios. El login todavía usa los usuarios en memoria.

Rama de este paso: `v2/6-spring-security-user-role-db-creation`

Rama anterior: `v2/5-1-spring-security-personalized-gui` · Rama siguiente: `v2/7-spring-security-db-configuration`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `db/springsecurity.sql`: base de datos, tablas, roles y dos usuarios.
- `auth/`: entidades, repositorios, servicios y DTO.
- `application.properties`: conexión a MariaDB.

## Cómo ejecutarlo

1. Carga la base de datos (una sola vez para todo el curso). El script crea `springsecurity`, los roles y dos usuarios:

   ```bash
   mariadb -u root -p < db/springsecurity.sql
   ```

2. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Ejecuta las pruebas de los repositorios: `./mvnw test`.
- El login sigue siendo `user` / `password`. Se conecta a la base en el paso 7.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
