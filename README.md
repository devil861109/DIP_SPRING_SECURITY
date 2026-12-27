# Ejercicio. Dale permiso a tu front

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Una página en el puerto 5500 le pide datos a tu API. El navegador la bloquea hasta que tú das permiso.

Es individual.

Rama de este ejercicio: `v2/12-ejercicio-cors`

Sale de: `v2/12-spring-security-jwt-rest` · Solución: `v2/12-ejercicio-cors-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- `laboratorio/contactos.html`: el front. Tiene dos botones, uno para entrar y otro para ver los contactos.
- `ServidorDelLaboratorio`: lo publica en el puerto 5500. No necesitas instalar nada.
- `SecurityConfiguration`: un comentario marca dónde va tu bean.
- `EjercicioTest`: cuatro pruebas. Tres empiezan en rojo.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/12-ejercicio-cors` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Si no cargaste el catálogo de contactos en el paso 12, cárgalo:

   ```bash
   mariadb -u root -p springsecurity < src/main/resources/agenda.sql
   ```

5. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Arranca la aplicación con el triángulo verde de `SpringSecurityApplication`.
2. Ejecuta el `main` de `ServidorDelLaboratorio`, sin detener la aplicación. Está en `src/test/java`, en el paquete `laboratorio`.
3. Abre `http://localhost:5500/contactos.html` y pulsa **Entrar**. Funciona, porque `AuthController` trae `@CrossOrigin("*")`.
4. Pulsa **Ver contactos**. Dice *Failed to fetch*. La causa está en la consola del navegador, con F12.
5. Escribe el bean `corsConfigurationSource` en `SecurityConfiguration`. Da permiso a `http://localhost:5500`, con GET y POST, y con las cabeceras `Authorization` y `Content-Type`.
6. Quita `@CrossOrigin("*")` de `AuthController`. Tu bean ya cubre el login, y solo para tu página.
7. Reinicia, recarga y pulsa los dos botones. Ahora ves los contactos.
8. Abre `http://127.0.0.1:5500/contactos.html` y pulsa **Entrar**. Falla. Escribe en una frase por qué.

## Cuándo terminas

Terminas cuando las cuatro pruebas de `EjercicioTest` quedan en verde y `AuthController` ya no tiene `@CrossOrigin`.

## Pistas

- El bean se llama exactamente `corsConfigurationSource`.
- El origen lleva esquema y puerto, y no termina en diagonal.
- Si olvidas `Authorization` en las cabeceras, entras pero no ves los contactos.
- Si nada cambia, recarga con Ctrl+Shift+R.
