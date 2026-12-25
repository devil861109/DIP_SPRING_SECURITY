# Renovar el token en la API

`POST /api/auth/login` devuelve dos tokens:

| Campo | Para qué sirve | Duración |
|---|---|---|
| `token` | Entrar a la API, en la cabecera `Authorization` | 15 minutos |
| `refreshToken` | Pedir un token nuevo | 1 día |

El claim `typ` los distingue: la API rechaza un `refresh`, y `/refresh` rechaza un `access`.

## Pedir un token nuevo

```bash
curl -X POST http://localhost:8090/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -d "{\"refreshToken\":\"$REFRESH_TOKEN\"}"
```

La respuesta trae un `token` nuevo y el mismo `refreshToken`. Si el token de renovación es inválido o ya caducó,
la respuesta es 401 y hay que iniciar sesión otra vez.

## Límites de este ejemplo

- Los tokens no se guardan en la base, así que no se pueden revocar antes de que caduquen.
- El token de renovación no cambia en cada uso. En producción conviene rotarlo y detectar si se usa dos veces.
