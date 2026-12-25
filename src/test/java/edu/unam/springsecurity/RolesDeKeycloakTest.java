package edu.unam.springsecurity;

import edu.unam.springsecurity.config.RolesDeKeycloak;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RolesDeKeycloakTest {
    @Test
    void losRolesDelRealmSeVuelvenRolesDeSpring() {
        var token = OidcIdToken.withTokenValue("t").subject("1")
                .claim("realm_access", Map.of("roles", List.of("USER", "ADMIN"))).build();
        assertThat(roles(token)).containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void sinRolesNoFalla() {
        assertThat(roles(OidcIdToken.withTokenValue("t").subject("1").build())).isEmpty();
    }

    private List<String> roles(OidcIdToken token) {
        return new RolesDeKeycloak().mapAuthorities(List.of(new OidcUserAuthority(token)))
                .stream().map(GrantedAuthority::getAuthority).map(String::valueOf).toList();
    }
}
