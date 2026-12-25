# Paso 1. La primera configuración propia

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Se reemplaza la configuración automática por un `SecurityFilterChain` y un usuario en memoria.

Rama de este paso: `v2/1-spring-security-disable-authentication-complete`

Rama anterior: `v2/0-spring-security-hello-world` · Rama siguiente: `v2/2-spring-security-thymeleaf-integration`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `security/SecurityConfiguration`: cadena de filtros, login de formulario, HTTP Basic y un `UserDetailsService` en memoria.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Entra con `pepe` / `sanchez`.
- Prueba HTTP Basic: `curl -u pepe:sanchez http://localhost:8090/auth/welcome`.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- `User.withDefaultPasswordEncoder()` está marcado como obsoleto porque solo sirve para ejemplos. En el paso 7 se usa BCrypt.
