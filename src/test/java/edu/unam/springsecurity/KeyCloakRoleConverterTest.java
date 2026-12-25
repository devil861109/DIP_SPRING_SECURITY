package edu.unam.springsecurity;

import edu.unam.springsecurity.security.KeyCloakRoleConverter;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeyCloakRoleConverterTest {
    @Test
    void agregaElPrefijoRole() {
        Jwt jwt = token().claim("realm_access", Map.of("roles", List.of("USER", "ADMIN"))).build();
        assertThat(new KeyCloakRoleConverter().convert(jwt)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void sinRolesNoFalla() {
        assertThat(new KeyCloakRoleConverter().convert(token().build())).isEmpty();
    }

    private Jwt.Builder token() {
        return Jwt.withTokenValue("t").header("alg", "RS256").subject("1");
    }
}
