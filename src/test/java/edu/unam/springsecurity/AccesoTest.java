package edu.unam.springsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(properties = {"GITHUB_CLIENT_ID=prueba", "GITHUB_CLIENT_SECRET=prueba"})
class AccesoTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void elInicioEsPublico() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/oauth2/authorization/github")));
    }

    @Test
    void elPerfilPideLogin() throws Exception {
        mvc.perform(get("/perfil")).andExpect(status().is3xxRedirection());
    }

    @Test
    void laPeticionLlevaPkce() throws Exception {
        mvc.perform(get("/oauth2/authorization/github"))
                .andExpect(header().string("Location", containsString("code_challenge_method=S256")));
    }

    @Test
    void elPerfilMuestraElLogin() throws Exception {
        mvc.perform(get("/perfil").with(oauth2Login().attributes(a -> a.put("login", "ana"))))
                .andExpect(status().isOk()).andExpect(content().string(containsString("ana")));
    }

    @Test
    void adminSoloConRolAdmin() throws Exception {
        mvc.perform(get("/admin").with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(oauth2Login().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    void salirPideCsrfYVuelveAlInicio() throws Exception {
        mvc.perform(post("/logout").with(oauth2Login())).andExpect(status().isForbidden());
        mvc.perform(post("/logout").with(oauth2Login()).with(csrf())).andExpect(redirectedUrl("/"));
    }
}
