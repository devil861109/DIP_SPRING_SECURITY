# Paso 10.1. Un directorio propio

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El mismo LDAP embebido con una estructura de escuela: administradores, profesores y alumnos.

Rama de este paso: `v2/10-1-spring-security-ldap-unboundid-unam`

Rama anterior: `v2/10-spring-security-ldap-unboundid` · Rama siguiente: `v2/11-spring-security-jwt-thymeleaf`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `unam.ldif`: el directorio.
- `SecurityConfiguration`: comparación de contraseñas y rutas por grupo.
- `LdapSha256PasswordEncoder`: lee las contraseñas `{SHA256}`.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- `arivero` / `password`: revisa qué rutas abre según sus grupos en `unam.ldif`.
- `jlopez` / `Alumno123` tiene la contraseña en `{SHA256}` y `pramirez` / `Alumno123` en `{CRYPT}`.
- `mgarcia` / `Alumno123` no puede abrir `/admin`.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Hay contraseñas en texto plano y en SHA-256 para comparar formatos. En un directorio real se usa un algoritmo lento, como BCrypt.
