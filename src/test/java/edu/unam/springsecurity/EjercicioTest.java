package edu.unam.springsecurity;

import edu.unam.springsecurity.security.RegistroDeToken;
import edu.unam.springsecurity.system.service.CatContactTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar hay tres en rojo. Terminas cuando todo queda en verde. No necesita Keycloak, pero sí MariaDB encendida. */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class EjercicioTest {
    private static final String JWT = "spring.security.oauth2.resourceserver.jwt.";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private Environment configuracion;
    @Autowired
    private RegistroDeToken registro;
    @MockitoBean
    private CatContactTypeService service;

    @Test
    void revisaQuienEmitioElTokenYParaQuien() {
        assertThat(configuracion.getProperty(JWT + "issuer-uri")).as("issuer-uri").isNotBlank();
        assertThat(configuracion.getProperty(JWT + "audiences")).as("audiences").isNotBlank();
    }

    @Test
    void unUserNoDaDeAlta() throws Exception {
        mvc.perform(alta("ROLE_USER")).andExpect(status().isForbidden());
    }

    @Test
    void elTokenNoSaleEnElLog(CapturedOutput consola) {
        Jwt token = Jwt.withTokenValue("aaa.bbb.ccc").header("alg", "RS256").subject("4821").build();
        registro.llego(new AuthenticationSuccessEvent(new JwtAuthenticationToken(token)));
        assertThat(consola).doesNotContain("aaa.bbb.ccc");
    }

    /** Esta ya está en verde y así debe seguir. */
    @Test
    void unAdminDaDeAltaSinTokenCsrf() throws Exception {
        mvc.perform(alta("ROLE_ADMIN")).andExpect(status().isCreated());
    }

    private static MockHttpServletRequestBuilder alta(String rol) {
        return post("/v1/contact-type").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Deportivo\"}")
                .with(jwt().authorities(new SimpleGrantedAuthority(rol)));
    }
}
