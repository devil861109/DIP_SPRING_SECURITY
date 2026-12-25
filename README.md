# Paso 12. API REST con JWT

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Sin páginas: el cliente pide el token y lo manda en la cabecera `Authorization`.

Rama de este paso: `v2/12-spring-security-jwt-rest`

Rama anterior: `v2/11-2-spring-security-api-development` · Rama siguiente: `v2/13-spring-security-oauth2-github`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `security/controller/AuthController`: `/api/auth/login` y `/api/auth/refresh`.
- `system/controller/CatContactTypeController`: el recurso protegido.
- `security/exception/RestExceptionHandler`: errores en JSON.
- `REFRESH_TOKEN.md`: el flujo.

## Cómo ejecutarlo

1. Carga la base de datos (una sola vez para todo el curso). El script crea `springsecurity`, los roles y dos usuarios:

   ```bash
   mariadb -u root -p < db/springsecurity.sql
   ```

2. Carga el catálogo de contactos:

   ```bash
   mariadb -u root -p springsecurity < src/main/resources/agenda.sql
   ```

3. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Pide el token:

  ```bash
  curl -X POST http://localhost:8090/api/auth/login \
    -H 'Content-Type: application/json' \
    -d '{"username":"user@unam.mx","password":"user"}'
  ```
- Úsalo:

  ```bash
  curl http://localhost:8090/v1/contact-type/get-contact-types \
    -H "Authorization: Bearer $TOKEN"
  ```
- Con una contraseña equivocada, sin token o con uno caducado, la respuesta es 401.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Aquí CSRF se desactiva: el navegador no manda la cabecera `Authorization` solo.
