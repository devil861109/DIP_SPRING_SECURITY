package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.model.UserInfoRole;
import edu.unam.springsecurity.security.jwt.JWTTokenProvider;
import edu.unam.springsecurity.security.model.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.Cookie;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.Date;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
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
    private JWTTokenProvider tokenProvider;

    private UserDetailsImpl usuario() {
        return usuario("ana@unam.mx");
    }

    private UserDetailsImpl usuario(String correo) {
        UserInfoRole rol = new UserInfoRole();
        rol.setUsrRoleName("USER");
        UserInfo info = new UserInfo();
        info.setUseId(1L);
        info.setUseFirstName("Ana");
        info.setUseLastName("Lopez");
        info.setUseEmail(correo);
        info.setUsePasswd("$2a$11$hashDePrueba");
        info.setUseInfoRoles(Set.of(rol));
        return UserDetailsImpl.build(info);
    }

    @Test
    void elTokenNoLlevaLaContrasena() {
        String token = tokenProvider.generateJwtToken(usuario());
        String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
        assertThat(payload).doesNotContain("$2a$", "password", "usePasswd");
        assertThat(tokenProvider.getSubject(token)).isEqualTo("ana@unam.mx");
        assertThat(tokenProvider.validateJwtToken(token)).isTrue();
    }

    @Test
    void firmaDeOtraLlaveSeRechaza() {
        String ajeno = Jwts.builder().subject("ana@unam.mx").issuer("UNAM").audience().add("JAVA").and()
                .claim("typ", "access").expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Jwts.SIG.HS256.key().build()).compact();
        assertThat(tokenProvider.validateJwtToken(ajeno)).isFalse();
    }

    @Test
    void elRefreshNoSirveComoAcceso() throws Exception {
        String refresh = tokenProvider.generateRefreshToken(usuario());
        assertThat(tokenProvider.validateRefreshToken(refresh)).isTrue();
        assertThat(tokenProvider.validateJwtToken(refresh)).isFalse();
        assertThat(tokenProvider.getRefreshExpiryDuration()).isGreaterThan(tokenProvider.getExpiryDuration());
    }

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
        mvc.perform(get("/admin").with(user("user").authorities(new SimpleGrantedAuthority("USER")))).andExpect(status().isForbidden());
    }

    @Test
    void adminSiEntra() throws Exception {
        mvc.perform(get("/admin").with(user("admin").authorities(new SimpleGrantedAuthority("ADMIN")))).andExpect(status().isOk());
    }

    @Test
    void sinTokenCsrfNoHayLogin() throws Exception {
        mvc.perform(post("/token").param("username", "x").param("password", "y")).andExpect(status().isForbidden());
    }

    @Test
    void elTokenCsrfNoCambiaEnCadaPeticion() throws Exception {
        UserDetailsImpl usuario = usuario("user@unam.mx"); // existe en db/springsecurity.sql
        mvc.perform(get("/").cookie(new Cookie("token", tokenProvider.generateJwtToken(usuario)),
                        new Cookie("XSRF-TOKEN", "abc")))
                .andExpect(cookie().doesNotExist("XSRF-TOKEN"));
    }

    @Test
    void salirBorraLaCookieDelToken() throws Exception {
        mvc.perform(post("/doLogout").with(csrf()).cookie(new Cookie("token", "x")))
                .andExpect(redirectedUrl("/")).andExpect(cookie().maxAge("token", 0));
    }
}
