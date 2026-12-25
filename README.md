# Paso 13. Entrar con GitHub

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La aplicación deja de pedir contraseñas: GitHub identifica a la persona. Es el flujo mínimo.

Rama de este paso: `v2/13-spring-security-oauth2-github`

Rama anterior: `v2/12-spring-security-jwt-rest` · Rama siguiente: `v2/13-1-spring-security-oauth2-github-roles`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `pom.xml`: `spring-boot-starter-security-oauth2-client`.
- `application.properties`: el registro del cliente, con los valores en variables de entorno.
- `SecurityConfiguration`: `oauth2Login`.

## Cómo ejecutarlo

1. Registra una *OAuth App* en GitHub (Settings, Developer settings, OAuth Apps) con el callback `http://localhost:8080/login/oauth2/code/github` y exporta sus datos:

   ```bash
   export GITHUB_CLIENT_ID=...
   export GITHUB_CLIENT_SECRET=...
   ```

2. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8080`. En Windows usa `mvnw.cmd` y define las variables con `$env:NOMBRE="valor"`.

## Qué probar

- Abre `http://localhost:8080` y pulsa «Entrar con GitHub».
- En la pestaña Red del navegador busca las tres URL del flujo y los parámetros `state` y `code_challenge`.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- El *client secret* nunca va en el repositorio. Si se publica, hay que revocarlo en GitHub: borrarlo del archivo no basta.
- PKCE aparece sin configurarlo: Spring Security 7 lo activa también para clientes con secreto.
