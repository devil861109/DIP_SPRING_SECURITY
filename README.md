# Ejercicio. Arregla el log de tu proyecto

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El paso 8 escribe en la consola con `System.out` y no dice quién entró. Lo dejas listo para producción.

Es individual.

Rama de este ejercicio: `v2/8-ejercicio-logging`

Sale de: `v2/8-spring-security-user-registry` · Solución: `v2/8-ejercicio-logging-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué ya viene en la rama

- El proyecto del paso 8.
- `EjercicioTest`: cuatro pruebas que leen la consola.
- `application-prod.properties` y `logback-spring.xml`: la configuración de producción, para el extra.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/8-ejercicio-logging` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Enciende tu MariaDB con la base `springsecurity` del curso. Si tu contraseña es otra, ponla en **Run > Edit Configurations > Environment variables**, como `SPRING_DATASOURCE_PASSWD=tu_clave`.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Crea `RequestIdFilter` en un paquete `logging`: un número de 8 caracteres para cada petición.
2. Agrega `[%X{requestId}]` a `logging.pattern.console`.
3. Crea `AuditoriaLogin`: `login correcto usuario=...` en INFO y `login fallido motivo=...` en WARN.
4. Quita los `System.out.println` de `HomeController`.
5. En `UserInfoServiceImpl.save`, no escribas el objeto completo: basta su id.
6. En `UserDetailsServiceImpl`, baja a DEBUG la línea que escribe el correo.

## Cuándo terminas

Las pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando todas quedan en verde. Los puntos 4 y 5 no tienen prueba: revísalos tú.

## Pistas

- El filtro extiende `OncePerRequestFilter` y lleva `@Component` y `@Order(Ordered.HIGHEST_PRECEDENCE)`.
- Quita el número en un `finally`, o lo hereda la siguiente petición.
- `AuditoriaLogin` usa `@EventListener` con `AuthenticationSuccessEvent` y `AbstractAuthenticationFailureEvent`.
- Si el login falla no escribas el usuario: a veces ahí teclean la contraseña.

## Extra. Como en producción

Hazlo cuando `EjercicioTest` esté en verde.

1. En **Run > Edit Configurations**, escribe `prod` en **Active profiles** y arranca.
2. Entra una vez bien y otra mal.
3. Abre la carpeta `logs`. `app.log` tiene todo y `seguridad.log` solo los accesos.
4. Revisa los límites en los dos archivos de configuración: tamaño, días y tope total.

En un contenedor no uses archivos: escribe a la consola, y Docker o la nube lo guardan. Ahí el límite lo pone quien lo recoge.
