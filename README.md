# Paso 14. Entrar con Keycloak

Diplomado de Java, UNAM. Módulo 09, Spring Security.

El mismo código del paso 13.1 con un proveedor de identidad propio. Ahora es OpenID Connect y los roles vienen del proveedor.

Rama de este paso: `v2/14-spring-security-oauth2-keycloak`

Rama anterior: `v2/13-1-spring-security-oauth2-github-roles` · Rama siguiente: `v2/14-1-spring-security-oauth2-keycloak-api`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2 y Docker.

## Qué se agrega en este paso

- `docker-compose.yml` y `keycloak/import/`: Keycloak con el realm, los clientes, los roles y dos usuarios ya creados.
- `application.yml`: basta `issuer-uri`; Spring descubre el resto.
- `config/RolesDeKeycloak`: lee `realm_access.roles` del ID token.
- `SecurityConfiguration`: la salida también cierra la sesión en Keycloak.

## Cómo ejecutarlo

1. Prepara los secretos locales y cambia los valores del archivo `.env`:

   ```bash
   cp .env.example .env
   ```

2. Levanta Keycloak en `http://localhost:8080`:

   ```bash
   docker compose up -d
   ```

3. Arranca la aplicación con los secretos cargados:

   ```bash
   set -a; . ./.env; set +a
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd` y define las variables con `$env:NOMBRE="valor"`.

## Qué probar

- Abre `http://localhost:8090`. Entra con `ana` (USER): `/admin` responde 403.
- Entra con `luis` (USER y ADMIN): `/admin` abre.
- Sal y vuelve a entrar: esta vez sí pide la contraseña.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- El realm solo se importa la primera vez. Si cambias el JSON, borra el contenedor con `docker compose down` y vuelve a levantarlo.
