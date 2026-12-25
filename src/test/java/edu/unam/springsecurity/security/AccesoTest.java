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
    void bindCorrectoConRoles() throws Exception {
        mvc.perform(formLogin().user("bob").password("bobspassword")).andExpect(authenticated().withRoles("DEVELOPERS"));
    }

    @Test
    void contrasenaIncorrecta() throws Exception {
        mvc.perform(formLogin().user("bob").password("mala")).andExpect(unauthenticated());
    }

}
