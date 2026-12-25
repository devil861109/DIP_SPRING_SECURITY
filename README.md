# Paso 0. Hola mundo con Spring Security

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La aplicación más pequeña posible: un controlador y la dependencia de Spring Security. Con solo agregarla, todo queda protegido.

Rama de este paso: `v2/0-spring-security-hello-world`

Rama siguiente: `v2/1-spring-security-disable-authentication-complete`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `pom.xml`: `spring-boot-starter-security`.
- `HelloWorldController`: responde en `/auth/welcome`.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Abre `http://localhost:8090/auth/welcome`: aparece el login que genera Spring.
- Entra con el usuario `user` y la contraseña que se imprime en la consola al arrancar.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
