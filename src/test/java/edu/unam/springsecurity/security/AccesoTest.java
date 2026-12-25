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
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.Date;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
    void sinTokenNoHayApi() throws Exception {
        mvc.perform(get("/v1/contact-type/get-contact-types")).andExpect(status().isUnauthorized());
    }

    @Test
    void sinPermisoEs403() throws Exception {
        mvc.perform(get("/admin").with(user("ana").authorities(new SimpleGrantedAuthority("USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void credencialesIncorrectasSon401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nadie@unam.mx\",\"password\":\"x\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenDeAccesoNoRenueva() throws Exception {
        String acceso = tokenProvider.generateJwtToken(usuario());
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + acceso + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}
