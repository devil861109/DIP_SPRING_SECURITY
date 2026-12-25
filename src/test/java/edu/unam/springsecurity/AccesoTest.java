package edu.unam.springsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(KeycloakDePrueba.class)
class AccesoTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ClientRegistrationRepository clientes;

    @Test
    void elInicioEsPublico() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/oauth2/authorization/keycloak")));
    }

    @Test
    void laPeticionLlevaPkceYNonce() throws Exception {
        mvc.perform(get("/oauth2/authorization/keycloak"))
                .andExpect(header().string("Location", startsWith(KeycloakDePrueba.REALM)))
                .andExpect(header().string("Location", containsString("code_challenge_method=S256")))
                .andExpect(header().string("Location", containsString("nonce=")));
    }

    @Test
    void elPerfilMuestraAlUsuario() throws Exception {
        mvc.perform(get("/perfil").with(oidcLogin().idToken(t -> t.claim("preferred_username", "ana"))))
                .andExpect(status().isOk()).andExpect(content().string(containsString("ana")));
    }

    @Test
    void adminSoloConRolAdmin() throws Exception {
        mvc.perform(get("/admin").with(oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    void salirTambienCierraKeycloak() throws Exception {
        var keycloak = clientes.findByRegistrationId("keycloak");
        mvc.perform(post("/logout").with(oidcLogin().clientRegistration(keycloak)).with(csrf()))
                .andExpect(header().string("Location",
                        startsWith(KeycloakDePrueba.REALM + "/protocol/openid-connect/logout")));
    }
}
