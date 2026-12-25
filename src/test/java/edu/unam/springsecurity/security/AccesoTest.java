package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccesoTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void portadaPublica() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void anonimoVaAlLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void usuarioNoEntraAAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("user").roles("USER"))).andExpect(status().isForbidden());
    }

    @Test
    void adminSiEntra() throws Exception {
        mvc.perform(get("/admin").with(user("admin").roles("USER", "ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void loginCorrectoEIncorrecto() throws Exception {
        mvc.perform(formLogin().user("user").password("password")).andExpect(authenticated());
        mvc.perform(formLogin().user("user").password("mala")).andExpect(unauthenticated());
    }

}
