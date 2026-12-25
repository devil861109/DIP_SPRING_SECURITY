# Paso 5.1. La interfaz completa

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La misma seguridad del paso 5 con la plantilla visual que usa el resto del curso.

Rama de este paso: `v2/5-1-spring-security-personalized-gui`

Rama anterior: `v2/5-spring-security-personalized-logout` · Rama siguiente: `v2/6-spring-security-user-role-db-creation`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `static/`: estilos, imágenes y bibliotecas.
- `templates/`: todas las páginas con el nuevo diseño.

## Cómo ejecutarlo

1. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

- Repite las pruebas de los pasos 3 a 5: el comportamiento es el mismo.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
