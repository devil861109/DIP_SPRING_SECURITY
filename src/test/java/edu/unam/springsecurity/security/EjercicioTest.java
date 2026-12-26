package edu.unam.springsecurity.security;

import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. No deja datos en tu base. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EjercicioTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserInfoRepository usuarios;

    @Test
    void correoRepetidoRegresaAlFormulario() throws Exception {
        mvc.perform(registro("user@unam.mx", "secreto123"))
                .andExpect(status().isOk())
                .andExpect(view().name("signup_form"))
                .andExpect(content().string(containsString("Filomena")))
                .andExpect(content().string(not(containsString("secreto123"))));
    }

    @Test
    void laContrasenaCortaNoSeGuarda() throws Exception {
        mvc.perform(registro("nueva@unam.mx", "corta")).andExpect(view().name("signup_form"));
        assertNull(usuarios.findByUseEmail("nueva@unam.mx"));
    }

    @Test
    void adminVeLaListaSinHashes() throws Exception {
        mvc.perform(get("/usuarios").with(user("x").authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("user@unam.mx")))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void unUserNoVeLaLista() throws Exception {
        mvc.perform(get("/usuarios").with(user("x").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }

    private static MockHttpServletRequestBuilder registro(String correo, String contrasena) {
        return post("/process_register").with(csrf())
                .param("useEmail", correo).param("usePasswd", contrasena)
                .param("useFirstName", "Filomena").param("useLastName", "Mata");
    }
}
