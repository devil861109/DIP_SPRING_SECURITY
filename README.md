# Ejercicio. Ataca tu propia aplicación

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Otra página intenta usar tu sesión. Primero la detiene el token y después ves qué pasa sin él.

Es individual.

Rama de este ejercicio: `v2/5-ejercicio-csrf`

Sale de: `v2/5-spring-security-personalized-logout`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- `PerfilController`, `perfil.html` y `Perfiles`: una página para cambiar el correo.
- `PerfilControllerTest`: una prueba sin token y otra con token. Las dos están en verde.
- `laboratorio/ataque.html` y `laboratorio/ataque-correo.html`: las páginas que atacan.
- `ServidorDelLaboratorio`: publica esas páginas en el puerto 5500. No necesitas instalar nada.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/5-ejercicio-csrf` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `PerfilControllerTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=PerfilControllerTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Arranca la aplicación con el triángulo verde de `SpringSecurityApplication`.
2. Ejecuta el `main` de `ServidorDelLaboratorio`, sin detener la aplicación. Está en `src/test/java`, en el paquete `laboratorio`.
3. Entra a `http://localhost:8090` con `user` y `password`.
4. En otra pestaña abre `http://localhost:5500/ataque.html`. Responde 403: el token te cuidó.
5. En `SecurityConfiguration`, quita las diagonales de `.csrf(csrf -> csrf.disable())`. Reinicia, entra y abre el ataque otra vez. Ahora sí te saca de la sesión.
6. Entra de nuevo, abre `http://localhost:5500/ataque-correo.html` y mira tu correo en `/perfil`.
7. Ejecuta `PerfilControllerTest`. `sinTokenNoCambia` está en rojo: es tu alarma.
8. Vuelve a comentar la línea y ejecuta las pruebas.

## Cuándo terminas

Terminas cuando CSRF está encendido otra vez y las dos pruebas quedan en verde. Escribe en una frase qué condición se cumplió para que el ataque funcionara.

## Pistas

- Usa `localhost` en las dos pestañas, no `127.0.0.1`.
- La cookie sí viaja porque los dos están en `localhost`: el puerto no cuenta para `SameSite`.
- Si el ataque responde 403 después de apagar CSRF, falta reiniciar.
- Esto se hace solo contra tu propia aplicación.
