# Ejercicio. Revisa una conexión a LDAP

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Recibes una clase que se conecta al directorio de una empresa. Funciona, pero tiene cuatro problemas.

Es individual.

Rama de este ejercicio: `v2/10-1-ejercicio-ldap`

Sale de: `v2/10-1-spring-security-ldap-unboundid-unam` · Solución: `v2/10-1-ejercicio-ldap-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- `ejercicio/DirectorioEmpresa`: la clase con los problemas. La aplicación no la usa.
- `EjercicioTest`: una prueba por problema. Usa el directorio del paso 10.1.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/10-1-ejercicio-ldap` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Qué hacer

1. Abre `src/main/resources/unam.ldif` y contesta: ¿cuál es el DN completo de `pramirez`? ¿Qué patrón encuentra a cualquier persona? ¿El grupo guarda el uid o el DN?
2. Lee `DirectorioEmpresa` y encuentra los cuatro problemas antes de ejecutar las pruebas.
3. Corrígelos uno por uno.
4. Contesta: ¿cuál corregirías primero en un sistema real?

## Cuándo terminas

Las pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando todas quedan en verde.

## Pistas

- `env.getProperty("directorio.url")` lee un valor de la configuración.
- Busca `usuario = *` con el código original y mira cuántas personas regresa.
- `LdapQueryBuilder.query().base(...).where("uid").is(usuario)` escapa lo que escribió la persona.
