# Paso 11. JWT en una cookie

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La sesión del servidor se cambia por un token firmado que viaja en una cookie.

Rama de este paso: `v2/11-spring-security-jwt-thymeleaf`

Rama anterior: `v2/10-1-spring-security-ldap-unboundid-unam` · Rama siguiente: `v2/11-1-spring-security-jwt-thymeleaf-refresh`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `security/jwt/JWTTokenProvider`: crea y valida el token.
- `security/jwt/JWTAuthenticationFilter`: lee la cookie en cada petición.
- `security/logout/CustomLogoutSuccessHandler`: borra la cookie.
- `FLUJO.md`: el recorrido completo.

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

- Entra con `user@unam.mx` / `user` y busca la cookie `token` en las herramientas del navegador.
- Copia el token en un decodificador: se lee sin la llave. Por eso no lleva datos sensibles.
- Pulsa salir: la cookie desaparece y `/user` pide login.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- El navegador manda la cookie solo, así que CSRF se queda activo.
- El token dura 15 minutos (`jwt.expirationInSeconds`).
- La llave que trae `application.yml` es pública y solo sirve para la clase. Cámbiala con `SPRING_JWT_SECRET`.
