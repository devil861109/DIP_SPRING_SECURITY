# Ejercicio. Cada quien ve solo lo suyo

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La API revisa que traigas un token. No revisa que los datos que pides sean tuyos. Tú agregas esa revisión.

Es individual.

Rama de este ejercicio: `v2/12-ejercicio-datos-propios`

Sale de: `v2/12-spring-security-jwt-rest` · Solución: `v2/12-ejercicio-datos-propios-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- `UserController`: `GET /v1/users/{id}` responde con el nombre y el correo de un usuario. Dos comentarios marcan dónde escribir.
- `ProfileDTO`: lo que la API cuenta de una persona. No trae la contraseña.
- `RestExceptionHandler`: un método nuevo responde 403 cuando `@PreAuthorize` dice que no.
- `EjercicioTest`: cinco pruebas. Dos empiezan en rojo.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/12-ejercicio-datos-propios` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Arranca la aplicación. Pide un token con `user@unam.mx` en `POST /api/auth/login`. La respuesta trae tu id.
2. Pide `GET /v1/users/` con tu id. Después cambia el número por el de otra persona. También responde 200: ese es el problema.
3. Activa las reglas en los métodos: agrega `@EnableMethodSecurity` a `SecurityConfiguration`.
4. Pon `@PreAuthorize` en `getUser`. Pasa quien pide su propio id, o quien tiene el permiso `ADMIN`.
5. Escribe `GET /v1/users/me`. No recibe id: responde con los datos de quien trae el token.
6. Reinicia, pide otro token y repite el punto 2. Ahora responde 403.

## Cuándo terminas

Terminas cuando las cinco pruebas de `EjercicioTest` quedan en verde.

## Pistas

- Dentro de `@PreAuthorize`, `#id` es el parámetro del método y `principal` es tu `UserDetailsImpl`.
- La base guarda `ADMIN` sin `ROLE_`: usa `hasAuthority`, no `hasRole`.
- Si `@PreAuthorize` no hace nada, falta `@EnableMethodSecurity`.
- Para saber quién trae el token, recibe `@AuthenticationPrincipal UserDetailsImpl user`.
