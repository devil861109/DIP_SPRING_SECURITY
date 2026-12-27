# Ejercicio. Mide y revisa tus contraseñas

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Mides seis algoritmos en tu computadora con la misma contraseña, corriges código y revisas tablas con contraseñas bien y mal guardadas.

Es individual.

Rama de este ejercicio: `v2/3-ejercicio-password-encoders`

Sale de: `v2/3-spring-security-thymeleaf-integration2` · Solución: `v2/3-ejercicio-password-encoders-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- `MideAlgoritmosTest`: mide MD5, SHA-256, bcrypt, PBKDF2, scrypt y Argon2id. Cada uno tiene su método, igual que en las láminas.
- `Registro` y `Migracion`: el código que vas a corregir, cada uno con su prueba.
- `db/passwords_demo.sql`: las tablas de ejemplo. `VerTablas` las muestra sin base de datos.
- `TablasTest`: comprueba que las tablas son reales. Ya está en verde.
- `PepperPasswordEncoder` y `EncoderMedido`: dos envoltorios para bcrypt.
- Bouncy Castle, que piden Argon2 y scrypt, ya en el `pom.xml`.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/3-ejercicio-password-encoders` en **Remote** y elige **Checkout**.
2. Si IntelliJ avisa que cambió el `pom.xml`, pulsa el icono de recargar Maven.
3. Abre `MideAlgoritmosTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=MideAlgoritmosTest`. En Windows, `mvnw.cmd`.

## Qué hacer

### Ejercicio 1. Mide los algoritmos

Todos los métodos guardan la contraseña de Ana, `Verano2026`, con el mismo cronómetro.

1. Antes de ejecutar, escribe tu apuesta: ¿cuál va a tardar más y cuál menos?
2. Ejecuta `MideAlgoritmosTest` y mira la consola. El triángulo verde de la clase corre todo. El de cada método corre un solo algoritmo.
3. Mira las cinco líneas de `costosDeBcrypt` y elige el costo que quede entre 250 y 500 ms en tu computadora.
4. Llena la tabla con tus números y revisa si ganaste tu apuesta:

| Algoritmo | Tiempo en tu computadora | Memoria | Largo del hash |
|---|---|---|---|
| MD5 | | casi nada | 32 |
| SHA-256 | | casi nada | 64 |
| bcrypt, costo 12 | | 4 KB | 60 |
| PBKDF2, 600 mil vueltas | | casi nada | 96 |
| scrypt, N = 131072 | | 128 MB | 77 |
| Argon2id, 19 MB y 2 vueltas | | 19 MB | 97 |

Como referencia, en un servidor de prueba de 4 núcleos salió: MD5 y SHA-256, menos de 0.1 ms; bcrypt 12, 290 ms; PBKDF2, 180 ms; scrypt, 495 ms; Argon2id, 30 ms. Argon2id es rápido y no por eso es débil: lo que encarece el ataque es la memoria. MD5 y SHA-256 están aquí solo para comparar. No se usan para contraseñas.

### Ejercicio 2. Revisa este código

`passwords/Registro` tiene tres problemas. Uno impide que el login funcione. Encuéntralos, corrígelos y ejecuta `RegistroTest`.

### Ejercicio 3. Migra un hash

Un sistema viejo guardó MD5 sin prefijo. Cambia `Migracion.encoder()` para que lea lo viejo y escriba lo nuevo con `{bcrypt}`. Ejecuta `MigracionTest`.

### Ejercicio 4. Revisa las tablas

`db/passwords_demo.sql` crea doce ejemplos con las mismas cuatro personas: siete mal guardados y cinco bien. Las contraseñas son inventadas.

Para verlas sin base de datos, ejecuta el `main` de `VerTablas`, en `src/test/java`. Las imprime en la consola.

Para verlas en tu MariaDB en Docker, cambia `TU_CONTENEDOR` por el nombre que muestra `docker ps`:

```bash
docker cp db/passwords_demo.sql TU_CONTENEDOR:/tmp/passwords_demo.sql
docker exec -it TU_CONTENEDOR mariadb -u root -p -e "source /tmp/passwords_demo.sql"
```

El script crea su propia base, `passwords_demo`. No toca la base `springsecurity` del curso. Si ya existe, la vuelve a crear.

| Tabla | Qué enseña |
|---|---|
| `mala_1_texto_plano` | Quien abre la tabla ya entró |
| `mala_2_base64` | Codificar no protege |
| `mala_3_cifrada` | La llave está en la misma base |
| `mala_4_md5` | Sin sal, dos contraseñas iguales se notan |
| `mala_5_sal_fija` | Una sal para todos no sirve |
| `mala_6_columna_corta` | El hash quedó cortado y nadie entra |
| `mala_7_costo_bajo` | Buen algoritmo, costo mínimo |
| `buena_1_bcrypt` | Sal propia y costo medido |
| `buena_2_con_prefijo` | Cada fila dice qué algoritmo la hizo |
| `buena_3_migracion` | Cómo se ve a la mitad: todavía hay MD5 |
| `buena_4_pepper` | Un secreto extra que no está en la base |
| `buena_5_completa` | Fecha de cambio, intentos fallidos y bloqueo |

Contesta para cada tabla mala: ¿se nota que Ana y Luis usan la misma contraseña? ¿Se puede leer? ¿Qué cambiarías? Prueba estas consultas:

```sql
SELECT contrasena, COUNT(*) FROM mala_4_md5 GROUP BY contrasena HAVING COUNT(*) > 1;
SELECT correo, FROM_BASE64(contrasena) FROM mala_2_base64;
SELECT correo, AES_DECRYPT(FROM_BASE64(contrasena), (SELECT llave FROM mala_3_llave)) FROM mala_3_cifrada;
SELECT correo, LENGTH(contrasena) FROM mala_6_columna_corta;
SELECT COUNT(*) FROM buena_3_migracion WHERE contrasena NOT LIKE '{bcrypt}%';
```

### Extra. Mídelo en la aplicación

1. Arranca la aplicación y entra con `admin` y `password`.
2. Abre `http://localhost:8090/actuator/metrics/password.matches`. `COUNT` son los logins y `TOTAL_TIME`, los segundos en total.
3. Ejecuta `PruebaDeCargaTest` y mira cómo crece la espera cuando entran varias personas a la vez.

## Cuándo terminas

`MideAlgoritmosTest`, `TablasTest` y `PruebaDeCargaTest` siempre están en verde. Terminas cuando `RegistroTest` y `MigracionTest` también, y llenaste tu tabla de tiempos.

## Pistas

- `matches()` solo reconoce lo que hizo el mismo encoder.
- Para la migración: `DelegatingPasswordEncoder` y `setDefaultPasswordEncoderForMatches`.
- Si los tiempos saltan, conecta la laptop a la corriente y cierra programas.
