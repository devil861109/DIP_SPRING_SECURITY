# Paso 11.2. Consumir otras API

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La aplicación protegida consulta servicios externos y muestra el resultado.

Rama de este paso: `v2/11-2-spring-security-api-development`

Rama anterior: `v2/11-1-spring-security-jwt-thymeleaf-refresh` · Rama siguiente: `v2/12-spring-security-jwt-rest`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `system/service/`: clientes de PokéAPI, Rick and Morty y Petstore.
- `templates/`: una página para cada una y los formularios de mascotas.
- `PROYECTO_FINAL.md`: el enunciado del proyecto.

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

- Entra y abre `/pokemon`, `/rickmorty` y `/pets`. Necesitas conexión a internet.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
