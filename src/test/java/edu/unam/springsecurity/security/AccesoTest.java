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

@SpringBootTest(properties = "spring.ldap.embedded.port=0") // puerto libre para la prueba
@AutoConfigureMockMvc
class AccesoTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void textoPlano() throws Exception {
        mvc.perform(formLogin().user("arivero").password("password")).andExpect(authenticated().withRoles("ADMINISTRADORES", "PROFESORES"));
    }

    @Test
    void sha256() throws Exception {
        mvc.perform(formLogin().user("jlopez").password("Alumno123")).andExpect(authenticated().withRoles("ALUMNOS"));
    }

    @Test
    void bcrypt() throws Exception {
        mvc.perform(formLogin().user("pramirez").password("Alumno123")).andExpect(authenticated().withRoles("ALUMNOS"));
    }

    @Test
    void contrasenaIncorrecta() throws Exception {
        mvc.perform(formLogin().user("mgarcia").password("mala")).andExpect(unauthenticated());
    }

    @Test
    void alumnoNoEntraAAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("mgarcia").roles("ALUMNOS"))).andExpect(status().isForbidden());
    }

}
