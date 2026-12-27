# Ejercicio. Tu primer log

> Esta rama es la solución. Intenta primero el ejercicio en la rama sin `-solucion`.

Diplomado de Java, UNAM. Módulo 09, Spring Security.

Es el hola mundo del paso 0 con un controlador más, que escribe en la consola con `System.out`. Lo dejas con un log que sirva.

Es individual. No necesitas base de datos.

Rama de este ejercicio: `v2/0-ejercicio-logging`

Sale de: `v2/0-spring-security-hello-world` · Solución: `v2/0-ejercicio-logging-solucion`

**Versiones:** Java 17 o superior, Spring Boot 4.2.1, Spring Security 7.2.

## Qué ya viene en la rama

- El proyecto del paso 0.
- `PedidoController`: paga pedidos inventados. Cualquiera funciona y el 500 falla a propósito.
- Lombok en el `pom.xml`, para usar `@Slf4j`.
- `EjercicioTest`: seis pruebas que leen la consola.
- `application-prod.properties` y `logback-spring.xml`: la configuración de producción, para el extra.

## Cómo abrirlo en IntelliJ

1. En el menú **Git**, elige **Fetch**. Después abre la lista de ramas, busca `v2/0-ejercicio-logging` en **Remote** y elige **Checkout**.
2. Cambió el `pom.xml`: pulsa el icono de recargar Maven.
3. Si IntelliJ pide activar **annotation processing**, acéptalo. Lo necesita Lombok.
4. Abre `EjercicioTest` y pulsa el triángulo verde junto al nombre de la clase.

En la terminal es `./mvnw test -Dtest=EjercicioTest`. En Windows, `mvnw.cmd`.

## Míralo antes de cambiarlo

Arranca, entra con `user` y la contraseña de la consola, y abre:

- `http://localhost:8090/pedidos/512/pagar`
- `http://localhost:8090/pedidos/500/pagar`

Busca en la consola qué pasó con el pedido 500. ¿Sabes por qué falló?

Los filtros de seguridad escriben mucho. Para verlo más limpio, pon `SPRING_SECURITY_LOG_LEVEL=INFO` en **Run > Edit Configurations > Environment variables**.

## Qué hacer

1. En `HelloWorldController`, agrega `@Slf4j`, recibe un `Principal` en el método y escribe `saludo para {}` en INFO.
2. En `PedidoController`, quita los `System.out.println`. Al pagar, `pedido pagado id={}` en INFO.
3. Cuando falla, `no se pudo pagar id={}` en ERROR, con la excepción al final.
4. No escribas la tarjeta. La línea «Entrando a pagar...» bájala a DEBUG o bórrala.
5. Crea `AuditoriaLogin` en un paquete `logging`: `login correcto usuario={}` en INFO y `login fallido motivo={}` en WARN.
6. Crea `RequestIdFilter`, un número de 8 caracteres para cada petición, y agrega `[%X{requestId}]` a `logging.pattern.console`.

## Cuándo terminas

Las pruebas de `EjercicioTest` empiezan en rojo. Terminas cuando todas quedan en verde.

## Pistas

- `AuditoriaLogin` usa `@EventListener` con `AuthenticationSuccessEvent` y `AbstractAuthenticationFailureEvent`. No cambias nada de seguridad: Spring ya avisa de cada login.
- Si el login falla no escribas el usuario: a veces ahí teclean la contraseña.
- El filtro extiende `OncePerRequestFilter` y lleva `@Component` y `@Order(Ordered.HIGHEST_PRECEDENCE)`.
- Quita el número en un `finally`, o lo hereda la siguiente petición.

## Extra. Como en producción

Hazlo cuando `EjercicioTest` esté en verde.

1. En **Run > Edit Configurations**, escribe `prod` en **Active profiles** y arranca.
2. Entra una vez bien y otra mal.
3. Abre la carpeta `logs`. `app.log` tiene todo y `seguridad.log` solo los accesos.
4. Revisa los límites en los dos archivos de configuración: tamaño, días y tope total.

En un contenedor no uses archivos: escribe a la consola, y Docker o la nube lo guardan. Ahí el límite lo pone quien lo recoge.

## Después de este ejercicio

El curso sigue en `v2/1-spring-security-disable-authentication-complete`, que parte del paso 0 sin estos cambios. Cuando llegues al paso 8 puedes repetirlo con usuarios reales en `v2/8-ejercicio-logging`.
