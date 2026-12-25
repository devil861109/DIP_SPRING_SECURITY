package edu.unam.springsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    void elBotonMandaAGitHub() throws Exception {
        mvc.perform(get("/oauth2/authorization/github"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("https://github.com/login/oauth/authorize")))
                .andExpect(header().string("Location", containsString("state=")));
    }

    @Test
    void elPerfilMuestraElLogin() throws Exception {
        mvc.perform(get("/perfil").with(oauth2Login().attributes(a -> a.put("login", "ana"))))
                .andExpect(status().isOk()).andExpect(content().string(containsString("ana")));
    }
}
