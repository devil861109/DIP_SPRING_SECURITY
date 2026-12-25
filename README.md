# Paso 3. Rutas por rol

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Cada página pide un rol, y el menú muestra solo lo que el usuario puede abrir.

Rama de este paso: `v2/3-spring-security-thymeleaf-integration2`

Rama anterior: `v2/2-spring-security-thymeleaf-integration` · Rama siguiente: `v2/4-spring-security-personalized-login`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `SecurityConfiguration`: `/user` pide USER, `/admin` pide ADMIN; dos usuarios en memoria.
- `templates/`: atributos `sec:authorize` y `sec:authentication`.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Sin sesión, `/user` manda al login.
- Con `user` / `password`, `/user` abre y `/admin` responde 403.
- Con `admin` / `password` abren las dos.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Ocultar el enlace en la página no protege la ruta. Quien protege es `SecurityConfiguration`.
