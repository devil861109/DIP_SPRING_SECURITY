package edu.unam.springsecurity.ejercicio;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. No necesita base de datos. */
class EjercicioTest {
    private static final String SECRETO = "solo-para-la-prueba-0123456789-abcdefghij";

    @Test
    void uno_laLlaveLlegaDeLaConfiguracion() {
        String token = new TokensConProblemas(SECRETO).crear("ana", "ana@unam.mx", "55");
        var otra = new TokensConProblemas("otra-llave-de-prueba-9876543210-zyxwvut");
        assertThatThrownBy(() -> otra.validar(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void dos_elTokenDuraPoco() {
        Claims datos = crearYLeer();
        Duration vida = Duration.between(datos.getIssuedAt().toInstant(), datos.getExpiration().toInstant());
        assertThat(vida).isLessThanOrEqualTo(Duration.ofHours(1));
    }

    @Test
    void tres_noLlevaDatosPersonales() {
        assertThat(crearYLeer()).doesNotContainKeys("email", "telefono");
    }

    @Test
    void cuatro_rechazaElTokenDeOtroSistema() {
        String ajeno = Jwts.builder().subject("ana").issuer("OTRO").audience().add("OTRA").and()
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8))).compact();
        var tokens = new TokensConProblemas(SECRETO);
        assertThatThrownBy(() -> tokens.validar(ajeno)).isInstanceOf(JwtException.class);
    }

    private static Claims crearYLeer() {
        var tokens = new TokensConProblemas(SECRETO);
        return tokens.validar(tokens.crear("ana", "ana@unam.mx", "55 0000 0000"));
    }
}
