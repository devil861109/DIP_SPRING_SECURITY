# Ejercicio. Revisa un token

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Recibes una clase que crea y valida tokens. Tiene cuatro problemas.

Es individual.

Rama de este ejercicio: `v2/11-ejercicio-jwt`

Sale de: `v2/11-spring-security-jwt-thymeleaf` · Solución: `v2/11-ejercicio-jwt-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- `ejercicio/TokensConProblemas`: la clase que vas a corregir. La aplicación no la usa.
- `EjercicioTest`: una prueba por problema. No necesita base de datos.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/11-ejercicio-jwt` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Lee `TokensConProblemas` y encuentra los cuatro problemas antes de ejecutar las pruebas.
2. Ejecuta `EjercicioTest`. Las cuatro fallan por el mismo: JJWT rechaza una llave tan corta.
3. Corrígelos uno por uno.
4. Contesta: con el código original, alguien renuncia hoy a las 9. ¿Cuándo deja de tener acceso?

## Cuándo terminas

Las pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando todas quedan en verde.

## Pistas

- El constructor recibe la llave y no la usa.
- Compara el resto, línea por línea, con `JWTTokenProvider`.
