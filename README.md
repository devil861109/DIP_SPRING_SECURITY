# Paso 11.1. Renovar el token

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Un segundo token, de vida más larga, permite seguir trabajando sin volver a escribir la contraseña.

Rama de este paso: `v2/11-1-spring-security-jwt-thymeleaf-refresh`

Rama anterior: `v2/11-spring-security-jwt-thymeleaf` · Rama siguiente: `v2/11-2-spring-security-api-development`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `JWTTokenProvider`: claim `typ` para distinguir `access` de `refresh`.
- `HomeController`: `POST /refresh`.
- `REFRESH_TOKEN_JWT.md`: el flujo.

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

- Entra y revisa que haya dos cookies: `token` y `refresh_token`.
- Arranca con `SPRING_JWT_EXP_SECONDS=30` para ver caducar el token de acceso. Pulsa «Renew session» en el menú: vuelves a entrar sin escribir la contraseña.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Los tokens de renovación no se guardan en la base. Uno robado sirve hasta que caduque; para revocarlo habría que registrarlo.
