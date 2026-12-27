package edu.unam.springsecurity.security;

import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.ott.GenerateOneTimeTokenRequest;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ProtegerLoginTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private OneTimeTokenService enlaces;
    @Autowired
    private UserInfoRepository usuarios;

    @Test
    void conCincoFallosNiLaCorrectaEntra() throws Exception {
        for (int i = 0; i < 5; i++) {
            entrar("user@unam.mx", "mala").andExpect(unauthenticated());
        }
        entrar("user@unam.mx", "user").andExpect(unauthenticated());
        entrar("admin@unam.mx", "admin").andExpect(authenticated());
    }

    @Test
    void entrarBienReiniciaLaCuenta() throws Exception {
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            for (int i = 0; i < 4; i++) {
                entrar("user@unam.mx", "mala").andExpect(unauthenticated());
            }
            entrar("user@unam.mx", "user").andExpect(authenticated());
        }
    }

    @Test
    void adminPideLosDosFactores() throws Exception {
        MockHttpSession sesion = (MockHttpSession) entrar("admin@unam.mx", "admin")
                .andExpect(authenticated()).andReturn().getRequest().getSession();
        mvc.perform(get("/admin").session(sesion)).andExpect(status().is3xxRedirection());
        mvc.perform(conEnlace("admin@unam.mx").session(sesion)).andExpect(authenticated());
        mvc.perform(get("/admin").session(sesion)).andExpect(status().isOk());
    }

    @Test
    void elEnlaceSoloNoAbreAdmin() throws Exception {
        MockHttpSession sesion = new MockHttpSession();
        mvc.perform(conEnlace("admin@unam.mx").session(sesion)).andExpect(authenticated());
        mvc.perform(get("/admin").session(sesion)).andExpect(status().is3xxRedirection());
    }

    @Test
    @Transactional
    void unaCuentaInactivaNoEntraConEnlace() throws Exception {
        usuarios.findByUseEmail("admin@unam.mx").setUseIdStatus(0);
        usuarios.flush();
        mvc.perform(conEnlace("admin@unam.mx")).andExpect(unauthenticated());
    }

    private ResultActions entrar(String correo, String clave) throws Exception {
        return mvc.perform(formLogin().user(correo).password(clave));
    }

    private MockHttpServletRequestBuilder conEnlace(String correo) {
        String token = enlaces.generate(new GenerateOneTimeTokenRequest(correo)).getTokenValue();
        return post("/login/ott").param("token", token).with(csrf());
    }
}
