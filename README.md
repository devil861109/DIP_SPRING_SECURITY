# Ejercicio. Revisa un resource server

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Alguien cambió la configuración del paso 14.1. Quedaron tres problemas y una trampa: algo que parece error y está bien.

Es individual.

Rama de este ejercicio: `v2/14-1-ejercicio-oauth2`

Sale de: `v2/14-1-spring-security-oauth2-keycloak-api` · Solución: `v2/14-1-ejercicio-oauth2-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- `application.yml`, `SecurityConfiguration` y `RegistroDeToken`: ahí están los problemas.
- `EjercicioTest`: cuatro pruebas. No necesitan Keycloak, pero sí la base de datos: enciende MariaDB (`localhost:3306`, base `springsecurity`) antes de ejecutarlas.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/14-1-ejercicio-oauth2` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Lee los tres archivos y anota qué cambiarías antes de ejecutar las pruebas.
2. Ejecuta `EjercicioTest`. Hay tres en rojo.
3. Corrige los tres problemas sin romper la que ya está en verde.
4. Contesta: el token dura una hora, se emitió a las 9:00 y a las 9:05 despiden a la persona. ¿Hasta cuándo entra?

## Cuándo terminas

Terminas cuando las cuatro pruebas de `EjercicioTest` quedan en verde. `AccesoTest`, la del paso 14.1, también vuelve a pasar.

## Pistas

- ¿Quién revisa que el token venga de tu Keycloak y sea para tu aplicación? Compara `application.yml` con el paso 14.1.
- Consultar y dar de alta no piden lo mismo.
- En producción, la dirección del emisor va por `https`.
- ¿Esta API usa cookies? De eso depende que CSRF pueda estar apagado.
