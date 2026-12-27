package edu.unam.springsecurity.security;

import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.model.UserInfoRole;
import edu.unam.springsecurity.security.jwt.JWTTokenProvider;
import edu.unam.springsecurity.security.model.UserDetailsImpl;
import edu.unam.springsecurity.security.service.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/** Con el servidor encendido: MockMvc no pasa por /error y no ve lo mismo que un cliente real. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RespuestaRealTest {
    @LocalServerPort
    private int puerto;

    @Autowired
    private JWTTokenProvider tokenProvider;

    @MockitoBean
    private UserDetailsServiceImpl usuarios;

    @Test
    void sinTokenEs401() throws Exception {
        assertThat(pedirAdmin(null)).isEqualTo(401);
    }

    @Test
    void conTokenPeroSinPermisoEs403() throws Exception {
        UserDetailsImpl ana = usuario();
        when(usuarios.loadUserByUsername("ana@unam.mx")).thenReturn(ana);
        assertThat(pedirAdmin(tokenProvider.generateJwtToken(ana))).isEqualTo(403);
    }

    private int pedirAdmin(String token) throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/admin"));
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        HttpClient cliente = HttpClient.newHttpClient();
        return cliente.send(peticion.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private UserDetailsImpl usuario() {
        UserInfoRole rol = new UserInfoRole();
        rol.setUsrRoleName("USER");
        UserInfo info = new UserInfo();
        info.setUseId(1L);
        info.setUseFirstName("Ana");
        info.setUseLastName("Lopez");
        info.setUseEmail("ana@unam.mx");
        info.setUsePasswd("$2a$11$hashDePrueba");
        info.setUseInfoRoles(Set.of(rol));
        return UserDetailsImpl.build(info);
    }
}
