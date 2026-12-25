# Paso 4. Tu propia pantalla de login

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El formulario que genera Spring se cambia por uno propio.

Rama de este paso: `v2/4-spring-security-personalized-login`

Rama anterior: `v2/3-spring-security-thymeleaf-integration2` · Rama siguiente: `v2/5-spring-security-personalized-logout`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `templates/login.html`: el formulario.
- `HomeController`: `GET /login` y los manejadores de éxito y de error.
- `SecurityConfiguration`: `loginPage("/login")`.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Abre `/user`: ahora aparece tu pantalla.
- Entra con `user` / `password` o `admin` / `password`.
- Mira el código fuente de la página: Thymeleaf agregó el campo oculto `_csrf`.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
