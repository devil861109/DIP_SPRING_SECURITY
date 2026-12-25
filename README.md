# Paso 8. Registro de usuarios

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Una persona nueva puede crear su cuenta.

Rama de este paso: `v2/8-spring-security-user-registry`

Rama anterior: `v2/7-spring-security-db-configuration` · Rama siguiente: `v2/10-spring-security-ldap-unboundid`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega en este paso

- `HomeController`: `GET /register` y `POST /process_register`.
- `templates/signup_form.html` y `register_success.html`.
- `FLUJO.md`: el recorrido del login, clase por clase.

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

- Crea una cuenta en `/register` y entra con ella.
- Consulta la tabla de usuarios: la contraseña está guardada como hash de BCrypt.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- El rol lo asigna el servidor. Nunca se toma del formulario, porque cualquiera podría registrarse como administrador.
