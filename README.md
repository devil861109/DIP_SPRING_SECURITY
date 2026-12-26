# Ejercicio. Dale permiso a otra página

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Una página de otro origen quiere leer tu portada. El navegador la bloquea hasta que tú das permiso.

Es individual.

Rama de este ejercicio: `v2/7-ejercicio-cors`

Sale de: `v2/7-spring-security-db-configuration` · Solución: `v2/7-ejercicio-cors-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- `laboratorio/lector.html`: la página que intenta leer.
- `ServidorDelLaboratorio`: la publica en el puerto 5500. No necesitas instalar nada.
- `SecurityConfiguration`: un comentario marca dónde va tu bean.
- `EjercicioTest`: tres pruebas. Dos empiezan en rojo.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/7-ejercicio-cors` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Arranca la aplicación con el triángulo verde de `SpringSecurityApplication`.
2. Ejecuta el `main` de `ServidorDelLaboratorio`, sin detener la aplicación. Está en `src/test/java`, en el paquete `laboratorio`.
3. Abre `http://localhost:5500/lector.html`. Dice *Failed to fetch*. La causa está en la consola del navegador, con F12.
4. Escribe el bean `corsConfigurationSource` en `SecurityConfiguration`. Permite el origen `http://localhost:5500`, con GET y POST.
5. Reinicia y recarga. Ahora ves el HTML de tu portada.
6. Abre `http://127.0.0.1:5500/lector.html`. Falla otra vez. Escribe en una frase por qué.

## Cuándo terminas

Terminas cuando las tres pruebas de `EjercicioTest` quedan en verde.

## Pistas

- El bean se llama exactamente `corsConfigurationSource`.
- El origen lleva esquema y puerto, y no termina en diagonal.
- Si nada cambia, recarga con Ctrl+Shift+R.
