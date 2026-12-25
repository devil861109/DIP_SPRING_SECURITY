package edu.unam.springsecurity;

import edu.unam.springsecurity.system.service.CatContactTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Las pruebas de la lámina «Las cuatro pruebas», sin Keycloak ni base de datos reales.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccesoTest {
    private static final String LISTA = "/v1/contact-type/get-contact-types";

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private CatContactTypeService service;

    @Test
    void sinTokenEs401() throws Exception {
        mvc.perform(get(LISTA)).andExpect(status().isUnauthorized());
    }

    @Test
    void conRolUserSeConsulta() throws Exception {
        mvc.perform(get(LISTA).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk());
    }

    @Test
    void sinRolEs403() throws Exception {
        mvc.perform(get(LISTA).with(jwt().authorities())).andExpect(status().isForbidden());
    }

    @Test
    void soloAdminDaDeAlta() throws Exception {
        mvc.perform(alta("ROLE_USER")).andExpect(status().isForbidden());
        mvc.perform(alta("ROLE_ADMIN")).andExpect(status().isCreated());
    }

    private MockHttpServletRequestBuilder alta(String rol) {
        return post("/v1/contact-type").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Deportivo\"}")
                .with(jwt().authorities(new SimpleGrantedAuthority(rol)));
    }
}
