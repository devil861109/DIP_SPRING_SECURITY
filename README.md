# Extra del paso 8. Proteger el login

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Rama opcional, para verla o probarla después de clase. El paso 10 no depende de ella.
Trae dos cosas: un límite de intentos y un segundo factor para `/admin`.

Rama: `v2/8-extra-proteger-login`

Sale de: `v2/8-spring-security-user-registry` · El curso sigue en: `v2/10-spring-security-ldap-unboundid`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2, MariaDB 10.6 o superior.

## Qué se agrega

- `IntentosDeLogin`: escucha los avisos de Spring Security y cuenta las contraseñas equivocadas de cada correo.
- `UserDetailsImpl.isAccountNonLocked()`: responde `false` cuando la cuenta juntó 5 fallos en 15 minutos.
- `SecurityConfiguration`: `@EnableMultiFactorAuthentication` y `/admin` con dos factores, la contraseña y un enlace de un solo uso.
- `EnlacePorConsola`: entrega el enlace. Aquí sale en la consola; en un sistema real va por correo.
- `login.html`: el segundo formulario, para pedir el enlace.

## Cómo ejecutarlo

1. Carga la base de datos (una sola vez para todo el curso). El script crea `springsecurity`, los roles y dos usuarios:

   ```bash
   mariadb -u root -p < db/springsecurity.sql
   ```

2. Arranca la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La aplicación queda en `http://localhost:8090`. En Windows usa `mvnw.cmd`.

## Qué probar

Límite de intentos:

1. Escribe 5 veces una contraseña equivocada para `user@unam.mx`.
2. Escribe la correcta: tampoco entra. `admin@unam.mx` sí puede entrar.
3. Espera 15 minutos o reinicia la aplicación, y vuelve a entrar.

Segundo factor:

1. Entra con `admin@unam.mx` y `admin`, y abre `/admin`: regresa al login porque falta un factor.
2. En el segundo formulario escribe `admin@unam.mx` y presiona "Send me a link".
3. Copia el enlace de la consola, ábrelo en el mismo navegador y confirma.
4. `/admin` ya abre.

Las mismas comprobaciones están automatizadas en `ProtegerLoginTest`: `./mvnw test`.

## Para comentar en clase

- Spring Security no trae el límite de intentos: avisa de cada fallo y tú decides qué hacer.
- Bloquear por correo tiene un costo: alguien puede dejar fuera a otra persona fallando a propósito. Por eso la espera es corta.
- La cuenta vive en memoria. Con varios servidores se guarda en la base de datos o en Redis.
- El mensaje de error es el mismo para la contraseña equivocada y la cuenta bloqueada, para no dar pistas.
- El enlace dura 5 minutos y sirve una sola vez.
