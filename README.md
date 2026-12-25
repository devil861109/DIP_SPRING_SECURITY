# Paso 7. Login contra la base de datos

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Spring busca al usuario en la tabla y compara la contraseña con BCrypt.

Rama de este paso: `v2/7-spring-security-db-configuration`

Rama anterior: `v2/6-spring-security-user-role-db-creation` · Rama siguiente: `v2/8-spring-security-user-registry`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `security/service/UserDetailsServiceImpl`: carga al usuario por correo.
- `security/model/UserDetailsImpl`: adapta la entidad a Spring Security.
- `SecurityConfiguration`: `DaoAuthenticationProvider`, `BCryptPasswordEncoder` y `@EnableMethodSecurity`.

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

- Entra con `user@unam.mx` / `user`: `/user` abre y `/admin` responde 403.
- Entra con `admin@unam.mx` / `admin`: `/admin` abre.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- La tabla guarda `USER` y `ADMIN` sin el prefijo `ROLE_`. Por eso las reglas usan `hasAuthority`. `hasRole("ADMIN")` buscaría `ROLE_ADMIN` y respondería 403.
