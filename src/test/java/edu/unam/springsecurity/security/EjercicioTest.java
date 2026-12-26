package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void sinSesionVaAlLogin() throws Exception {
        mvc.perform(get("/perfil")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void muestraElNombreYLosRoles() throws Exception {
        mvc.perform(get("/perfil").with(user("ana").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ana")))
                .andExpect(content().string(containsString("ROLE_USER")));
    }

    /** El menú ya trae un formulario de salida. El tuyo es otro, dentro del contenido: deben ser dos. */
    @Test
    void tieneSuPropioBotonDeSalidaConToken() throws Exception {
        String html = mvc.perform(get("/perfil").with(user("ana").roles("USER")))
                .andReturn().getResponse().getContentAsString();
        assertThat(html.split("action=\"/doLogout\"", -1)).hasSize(3);
        assertThat(html.split("name=\"_csrf\"", -1)).hasSize(3);
    }
}
