# Ejercicio. Tu página de perfil

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Integras una página de la plantilla y muestras los datos de quien entró.

Es individual.

Rama de este ejercicio: `v2/5-1-ejercicio-perfil`

Sale de: `v2/5-1-spring-security-personalized-gui` · Solución: `v2/5-1-ejercicio-perfil-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- El proyecto del paso 5.1, sin cambios.
- `EjercicioTest`: tres pruebas que dicen si ya quedó.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/5-1-ejercicio-perfil` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Crea la página `/perfil`. Puedes partir de `user.html` o de otra página de la plantilla.
2. Que solo la abra quien ya entró.
3. Muestra su nombre y sus roles.
4. Agrega dentro de la página un botón de salida, además del que ya trae el menú.
5. Arranca la aplicación y pruébala con `user` y con `admin`. La contraseña es `password`.

## Cuándo terminas

Dos pruebas de `EjercicioTest` empiezan en rojo y una ya está en verde. Terminas cuando las tres quedan en verde. ¿Por qué esa ya pasaba?

## Pistas

- ¿Hace falta una regla nueva? Lee la última línea de `authorizeHttpRequests`.
- Los datos salen con `sec:authentication="name"` y `sec:authentication="principal.authorities"`.
- El botón es un formulario POST a `/doLogout`. Con `th:action`, el token CSRF se agrega solo. Con `action`, responde 403.
- Los estilos van con `th:href="@{/vendors/...}"`.
