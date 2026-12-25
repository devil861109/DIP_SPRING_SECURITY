# Paso 10. LDAP con UnboundID

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El login usa un directorio LDAP que arranca dentro de la aplicación. No hay que instalar un servidor.

Rama de este paso: `v2/10-spring-security-ldap-unboundid`

Rama anterior: `v2/8-spring-security-user-registry` · Rama siguiente: `v2/10-1-spring-security-ldap-unboundid-unam`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `pom.xml`: `spring-boot-starter-ldap` y `unboundid-ldapsdk`.
- `ldap-data.ldif`: personas y grupos.
- `SecurityConfiguration`: autenticación por *bind* y roles a partir de los grupos.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Entra con `bob` / `bobspassword`.
- Prueba una contraseña equivocada: el directorio la rechaza.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- Este paso y el 10.1 no usan la base de datos de los pasos anteriores. El paso 11 la retoma donde se quedó el 8.
