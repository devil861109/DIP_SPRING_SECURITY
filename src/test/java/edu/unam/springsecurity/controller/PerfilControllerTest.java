package edu.unam.springsecurity.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Si alguien apaga CSRF, la primera prueba se pone en rojo y te avisa. */
@SpringBootTest
@AutoConfigureMockMvc
class PerfilControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void sinTokenNoCambia() throws Exception {
        mvc.perform(post("/perfil/correo")
                        .with(user("ana"))
                        .param("correo", "otro@correo.mx"))
                .andExpect(status().isForbidden());
    }

    @Test
    void conTokenSiCambia() throws Exception {
        mvc.perform(post("/perfil/correo")
                        .with(user("ana")).with(csrf())
                        .param("correo", "ana@correo.mx"))
                .andExpect(redirectedUrl("/perfil"));
    }
}
