# Paso 14.1. Una API protegida por Keycloak

Diplomado de Java, UNAM. Módulo 09, Spring Security.

La aplicación cambia de papel: ya no inicia sesión a nadie. Recibe un token, lo valida y decide.

Rama de este paso: `v2/14-1-spring-security-oauth2-keycloak-api`

Rama anterior: `v2/14-spring-security-oauth2-keycloak`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior y Docker.

## Qué se agrega en este paso

- `pom.xml`: `spring-boot-starter-security-oauth2-resource-server` en lugar del cliente.
- `application.yml`: `issuer-uri` y `audiences`.
- `security/KeyCloakRoleConverter`: roles del access token.
- `SecurityConfiguration`: consultar pide USER o ADMIN; dar de alta pide ADMIN.

## Cómo ejecutarlo

1. Prepara los secretos locales y cambia los valores del archivo `.env`:

   ```bash
   cp .env.example .env
   ```

2. Levanta Keycloak en `http://localhost:8080`:

   ```bash
   docker compose up -d
   ```

3. Carga el catálogo de contactos (usa la base `springsecurity` de los pasos anteriores):

   ```bash
   mariadb -u root -p springsecurity < db/agenda.sql
   ```

4. Carga los secretos en la terminal y arranca:

   ```bash
   set -a; . ./.env; set +a
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd` y define las variables con `$env:NOMBRE="valor"`.

## Qué probar

- Pide un token como aplicación, sin usuario:

  ```bash
  TOKEN=$(curl -s http://localhost:8080/realms/SpringBootAppTest/protocol/openid-connect/token \
    -d grant_type=client_credentials -d client_id=springbootapilector \
    -d client_secret=$KEYCLOAK_LECTOR_SECRET | jq -r .access_token)
  ```
- Consulta (200) y da de alta (403, porque este cliente solo tiene USER):

  ```bash
  curl -i http://localhost:8090/v1/contact-type/get-contact-types -H "Authorization: Bearer $TOKEN"
  curl -i -X POST http://localhost:8090/v1/contact-type -H "Authorization: Bearer $TOKEN" \
    -H 'Content-Type: application/json' -d '{"name":"Deportivo"}'
  ```
- Repite con el cliente `springbootapitest` y `$KEYCLOAK_CLIENT_SECRET`, que tiene ADMIN: el alta responde 201.
- Sin token, o con uno alterado o caducado, la respuesta es 401.

Las mismas comprobaciones están automatizadas: `./mvnw test`.

## Para comentar en clase

- No se usa el *password grant*: la RFC 9700 lo prohíbe.
- `audiences` rechaza los tokens del mismo realm que se emitieron para otra aplicación.
