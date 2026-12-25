package edu.unam.springsecurity;

import edu.unam.springsecurity.config.RolesDeGitHub;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RolesDeGitHubTest {
    private final RolesDeGitHub mapper = new RolesDeGitHub(Set.of("ana"));

    @Test
    void quienEstaEnLaListaEsAdmin() {
        assertThat(roles("ana")).containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void losDemasSonUser() {
        assertThat(roles("luis")).containsExactly("ROLE_USER");
    }

    private List<String> roles(String login) {
        return mapper.mapAuthorities(List.of(new OAuth2UserAuthority(Map.of("login", login))))
                .stream().map(GrantedAuthority::getAuthority).map(String::valueOf).toList();
    }
}
