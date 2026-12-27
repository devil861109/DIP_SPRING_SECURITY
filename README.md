# Extra del paso 11.2. La misma búsqueda, con una interfaz HTTP

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El buscador de Pokémon hace lo mismo que en el paso 11.2. Cambia quién escribe la llamada: antes la escribías tú con `RestClient`, ahora escribes una interfaz y Spring hace la llamada.

Rama de este extra: `v2/11-2-extra-interfaz-http`

Sale de: `v2/11-2-spring-security-api-development`. El curso sigue en `v2/12-spring-security-jwt-rest`, que no necesita este extra.

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué cambia

- `system/client/PokeApi`: la interfaz. Dice la ruta y qué regresa.
- `system/config/ApiClientsConfiguration`: `@ImportHttpServices` le pide a Spring que cree el cliente. Ya no hace falta el bean `pokeApi`.
- `application.yml`: la dirección va en `spring.http.serviceclient.pokeapi.base-url`. `pokeapi` es el nombre del grupo.
- `system/service/PokemonService`: usa la interfaz. El `catch` del 404 se queda igual.

## Qué no cambia

- El controlador, la vista, el DTO y los permisos.
- Los tiempos de espera de `spring.http.clients`: también valen para la interfaz.
- Las pruebas: `ApisExternasTest` es la misma del paso 11.2 y sigue en verde.
- Rick and Morty y PetStore siguen con `RestClient`, para que compares.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/11-2-extra-interfaz-http` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso.
4. Abre `ApisExternasTest` y pulsa el triángulo verde junto al nombre de la clase. No necesita internet.
5. Arranca la aplicación, abre `http://localhost:8090/pokemon` y busca `pikachu`. Aquí sí necesitas internet.

En la terminal es `./mvnw test -Dtest=ApisExternasTest`. En Windows, `mvnw.cmd`.

## Compara las dos ramas

En IntelliJ, abre `PokemonService`, clic derecho, **Git > Compare with Branch** y elige `v2/11-2-spring-security-api-development`.

Ahora contesta: si PokéAPI cambia la ruta, ¿qué archivo tocas en cada rama?
