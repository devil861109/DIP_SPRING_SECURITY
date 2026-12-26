package edu.unam.springsecurity.ejercicio;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/** Los cuatro problemas, corregidos. La aplicación no usa esta clase. */
public class TokensConProblemas {
    public static final String EMISOR = "UNAM";
    public static final String AUDIENCIA = "JAVA";

    private final SecretKey llave;

    /** @param secretoConfigurado el valor de jwt.secret, que llega de una variable de entorno */
    public TokensConProblemas(String secretoConfigurado) {
        this.llave = Keys.hmacShaKeyFor(secretoConfigurado.getBytes(StandardCharsets.UTF_8));
    }

    /** El correo y el teléfono no van en el token: cualquiera que lo tenga los puede leer. */
    public String crear(String usuario, String correo, String telefono) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario)
                .issuer(EMISOR)
                .audience().add(AUDIENCIA).and()
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(15, ChronoUnit.MINUTES)))
                .signWith(llave)
                .compact();
    }

    /** Lanza JwtException si el token no sirve. */
    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(llave)
                .requireIssuer(EMISOR)
                .requireAudience(AUDIENCIA)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
