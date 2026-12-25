# Paso 13.1. Perfil, roles y salida

Diplomado de Java, UNAM. Módulo 09, Spring Security.

GitHub dice quién es la persona. Qué puede hacer lo decide tu aplicación.

Rama de este paso: `v2/13-1-spring-security-oauth2-github-roles`

Rama anterior: `v2/13-spring-security-oauth2-github` · Rama siguiente: `v2/14-spring-security-oauth2-keycloak`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué se agrega en este paso

- `config/RolesDeGitHub`: da ROLE_USER a todos y ROLE_ADMIN a los de la lista `app.admins`.
- `SecurityConfiguration`: `/admin` por rol, página de inicio y salida.
- `templates/`: perfil con foto, administración y botón de salir.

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

- Entra y abre `/admin`: responde 403.
- Arranca con `APP_ADMINS=tu-login` y vuelve a entrar: ya abre.
- Sal y vuelve a entrar: GitHub no pide la contraseña, porque su sesión sigue abierta.

Las mismas comprobaciones están automatizadas: `./mvnw test`.
