# Paso 2. Páginas con Thymeleaf

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La aplicación ya tiene pantallas: inicio, usuario y administrador. Todavía son públicas.

Rama de este paso: `v2/2-spring-security-thymeleaf-integration`

Rama anterior: `v2/1-spring-security-disable-authentication-complete` · Rama siguiente: `v2/3-spring-security-thymeleaf-integration2`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `controller/HomeController` y los servicios que dan el texto de cada página.
- `templates/`: páginas y fragmentos compartidos.
- `SecurityConfiguration`: lista de rutas públicas.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Abre `/`, `/user` y `/admin` sin iniciar sesión: las tres responden.
- Abre una ruta que no esté en la lista, por ejemplo `/otra`: ya no pasa.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Las rutas públicas se escriben una por una. Un `"/**"` en `permitAll()` abriría toda la aplicación y anularía las reglas que siguen.
