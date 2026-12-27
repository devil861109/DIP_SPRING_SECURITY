package edu.unam.springsecurity.security;

import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.model.UserInfoRole;
import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import edu.unam.springsecurity.security.jwt.JWTTokenProvider;
import edu.unam.springsecurity.security.model.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar, dos pruebas están en rojo. Terminas cuando las cinco quedan en verde. */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JWTTokenProvider tokenProvider;
    /** Usuarios de mentira: la prueba no depende de lo que haya en tu base. */
    @MockitoBean
    private UserInfoRepository usuarios;

    private UserInfo ana;
    private UserInfo luis;
    private UserInfo jefa;

    @BeforeEach
    void preparar() {
        ana = usuario(1L, "Ana", "USER");
        luis = usuario(2L, "Luis", "USER");
        jefa = usuario(3L, "Jefa", "ADMIN");
    }

    @Test
    void anaVeSusDatos() throws Exception {
        pedir("/v1/users/1", ana)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@unam.mx"));
    }

    @Test
    void anaNoVeLosDeLuis() throws Exception {
        pedir("/v1/users/2", ana).andExpect(status().isForbidden());
    }

    @Test
    void laAdministradoraSiVeLosDeLuis() throws Exception {
        pedir("/v1/users/2", jefa)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("luis@unam.mx"));
    }

    @Test
    void meRespondeConQuienTraeElToken() throws Exception {
        pedir("/v1/users/me", luis)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("luis@unam.mx"));
    }

    @Test
    void sinTokenEs401() throws Exception {
        mvc.perform(get("/v1/users/1")).andExpect(status().isUnauthorized());
    }

    private ResultActions pedir(String ruta, UserInfo quien) throws Exception {
        String token = tokenProvider.generateJwtToken(UserDetailsImpl.build(quien));
        return mvc.perform(get(ruta).header("Authorization", "Bearer " + token));
    }

    private UserInfo usuario(Long id, String nombre, String permiso) {
        UserInfoRole rol = new UserInfoRole();
        rol.setUsrRoleName(permiso);
        UserInfo info = new UserInfo();
        info.setUseId(id);
        info.setUseFirstName(nombre);
        info.setUseLastName("Lopez");
        info.setUseEmail(nombre.toLowerCase() + "@unam.mx");
        info.setUsePasswd("$2a$11$hashDePrueba");
        info.setUseIdStatus(1);
        info.setUseInfoRoles(Set.of(rol));
        when(usuarios.findById(id)).thenReturn(Optional.of(info));
        when(usuarios.findByUseEmail(info.getUseEmail())).thenReturn(info);
        return info;
    }
}
