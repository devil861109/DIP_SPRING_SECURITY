# Paso 5. Cerrar sesión

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Se define la ruta de salida y qué se limpia al salir.

Rama de este paso: `v2/5-spring-security-personalized-logout`

Rama anterior: `v2/4-spring-security-personalized-login` · Rama siguiente: `v2/5-1-spring-security-personalized-gui`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `SecurityConfiguration`: `logoutUrl("/doLogout")`, borrado de la cookie y de la sesión.
- `page-templates.html`: la salida es un formulario POST.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Entra, pulsa salir y vuelve a abrir `/user`: pide login otra vez.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- La salida va por POST y con token CSRF. Si fuera un enlace, otro sitio podría cerrar la sesión del usuario.
