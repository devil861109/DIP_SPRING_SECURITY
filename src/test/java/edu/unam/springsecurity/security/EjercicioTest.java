package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void existeElUsuarioGerente() throws Exception {
        mvc.perform(formLogin().user("gerente").password("password"))
                .andExpect(authenticated().withRoles("GERENTE"));
    }

    @Test
    void gerenteYAdminAbrenReportes() throws Exception {
        mvc.perform(get("/reportes").with(user("gerente").roles("GERENTE"))).andExpect(status().isOk());
        mvc.perform(get("/reportes").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void userRecibe403() throws Exception {
        mvc.perform(get("/reportes").with(user("user").roles("USER"))).andExpect(status().isForbidden());
    }

    @Test
    void elMenuSoloSeLoMuestraAQuienPuede() throws Exception {
        mvc.perform(get("/").with(user("gerente").roles("GERENTE")))
                .andExpect(content().string(containsString("/reportes")));
        mvc.perform(get("/").with(user("user").roles("USER")))
                .andExpect(content().string(not(containsString("/reportes"))));
    }
}
