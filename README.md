# Ejercicio. Mejora el registro

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El registro del paso 8 funciona, pero le faltan tres cosas que una aplicación real necesita.

Es individual.

Rama de este ejercicio: `v2/8-ejercicio-registro`

Sale de: `v2/8-spring-security-user-registry` · Solución: `v2/8-ejercicio-registro-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- El proyecto del paso 8.
- `spring-boot-starter-validation`, ya en el `pom.xml`.
- `EjercicioTest`: tres pruebas. No dejan datos en tu base.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/8-ejercicio-registro` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Si el correo ya existe, regresa al formulario con un mensaje y sin perder lo escrito. La contraseña no se devuelve.
2. Valida en el servidor que la contraseña tenga 8 caracteres o más, aunque alguien se salte el navegador.
3. Crea `/usuarios`, solo para ADMIN. Lista nombre, correo y estado. Nunca el hash.
4. Agrega en `EjercicioTest` la prueba de que un USER recibe 403 en `/usuarios`.

## Cuándo terminas

Las tres pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando esas y la tuya quedan en verde.

## Pistas

- Para el punto 1, captura `UserInfoNotFoundException` en `processRegister` y devuelve `signup_form`.
- El formulario espera el objeto con el nombre `user`: usa `@ModelAttribute("user")`.
- Para el punto 2, `@Size(min = 8)` en el DTO, `@Valid` en el parámetro y `BindingResult` justo después.
- Para el punto 3, `@PreAuthorize("hasAuthority('ADMIN')")` y además una regla por ruta.
