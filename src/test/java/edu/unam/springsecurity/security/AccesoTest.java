package edu.unam.springsecurity.security;

import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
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
    @Autowired
    private UserInfoRepository usuarios;

    private static final GrantedAuthority CONTRASENA = FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY);
    private static final GrantedAuthority ENLACE = FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.OTT_AUTHORITY);

    @Test
    void portadaYRegistroPublicos() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void anonimoVaAlLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void usuarioNoEntraAAdmin() throws Exception {
        mvc.perform(get("/admin").with(user("user").authorities(new SimpleGrantedAuthority("USER"), CONTRASENA, ENLACE))).andExpect(status().isForbidden());
    }

    @Test
    void adminSiEntra() throws Exception {
        mvc.perform(get("/admin").with(user("admin").authorities(new SimpleGrantedAuthority("ADMIN"), CONTRASENA, ENLACE))).andExpect(status().isOk());
    }

    @Test
    @Transactional
    void elRegistroIgnoraElIdDelFormulario() throws Exception {
        String correo = usuarios.findById(2L).orElseThrow().getUseEmail();
        mvc.perform(post("/process_register").with(csrf())
                .param("useId", "2").param("useEmail", "intruso@unam.mx").param("usePasswd", "secreto123")
                .param("useFirstName", "Otra").param("useLastName", "Persona")).andExpect(status().isOk());
        assertEquals(correo, usuarios.findById(2L).orElseThrow().getUseEmail());
        assertNotEquals(2L, usuarios.findByUseEmail("intruso@unam.mx").getUseId());
    }

    @Test
    @Transactional
    void usuarioInactivoNoEntra() throws Exception {
        mvc.perform(formLogin().user("user@unam.mx").password("user")).andExpect(authenticated());
        usuarios.findById(1L).orElseThrow().setUseIdStatus(0);
        usuarios.flush();
        mvc.perform(formLogin().user("user@unam.mx").password("user")).andExpect(unauthenticated());
    }

}
