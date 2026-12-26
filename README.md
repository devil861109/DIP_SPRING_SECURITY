# Ejercicio. Una página solo para gerentes

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Agregas una página, un usuario y una regla nueva al paso 3.

Es individual.

Rama de este ejercicio: `v2/3-ejercicio-reportes`

Sale de: `v2/3-spring-security-thymeleaf-integration2` · Solución: `v2/3-ejercicio-reportes-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- El proyecto del paso 3, sin cambios.
- `EjercicioTest`: cuatro pruebas que dicen si ya quedó.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/3-ejercicio-reportes` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Crea la página `/reportes`.
2. Agrega el usuario `gerente`, con contraseña `password` y el rol `GERENTE`.
3. Permite que solo GERENTE y ADMIN la abran.
4. Muestra el enlace en el menú solo a ellos.
5. Arranca la aplicación y entra con los tres usuarios. `user` debe recibir 403.

## Cuándo terminas

Las pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando todas quedan en verde.

## Pistas

- La página es un `@GetMapping` en `HomeController` y un archivo en `templates`. Copia `admin.html` como punto de partida.
- La regla va antes de `anyRequest()`.
- El usuario nuevo también se pasa al `InMemoryUserDetailsManager`.
- En `roles()` se escribe `GERENTE`, sin `ROLE_`.
