# Ejercicio. Mejora el consumo de APIs

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Hay cuatro ejercicios. Elige dos.

Es individual.

Rama de este ejercicio: `v2/11-2-ejercicio-apis`

Sale de: `v2/11-2-spring-security-api-development` · Solución: `v2/11-2-ejercicio-apis-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- El proyecto del paso 11.2.
- `spring-boot-starter-cache`, ya en el `pom.xml`.
- `EjercicioTest`: una prueba por ejercicio. Un servidor local hace el papel de las APIs, así que no necesita internet.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/11-2-ejercicio-apis` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. **Todos los personajes.** `/rickmorty?personaje=rick` muestra solo el primero. Muéstralos todos.
2. **Anterior y Siguiente.** Agrega los botones con el parámetro `page` y el objeto `info` de la respuesta. Cada botón aparece solo si hay página. Necesita el 1.
3. **Caché.** Guarda los Pokémon ya consultados. `ditto`, `Ditto` y ` DITTO ` deben usar la misma respuesta.
4. **Solo ADMIN.** Permite crear y editar mascotas solo a ADMIN, y esconde los botones a los demás.

## Cuándo terminas

Las cuatro pruebas empiezan en rojo. Terminas cuando las dos que elegiste quedan en verde. Puedes ejecutar una sola con el triángulo verde de su método.

Si haces el 4, `ApisExternasTest.editarConservaLaCategoria` se pone en rojo, porque edita con un USER. Cámbiala a ADMIN: la regla cambió.

## Pistas

- 1: el servicio devuelve `List` y la vista usa `th:each`.
- 2: agrega `info` al record `Page`, con `next` y `prev`. Manda `page` como variable de la dirección, nunca concatenado.
- 3: `@EnableCaching` y `@Cacheable` con una `key` en minúsculas y sin espacios.
- 4: las reglas nuevas van antes de `/pets/**`. Los botones se esconden con `sec:authorize`.
