package edu.unam.springsecurity.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Se ejecuta cada vez que llega un token válido. */
@Slf4j
@Component
public class RegistroDeToken {
    @EventListener
    public void llego(AuthenticationSuccessEvent evento) {
        if (evento.getAuthentication().getPrincipal() instanceof Jwt jwt) {
            log.info("Token recibido, usuario={}", jwt.getSubject());
        }
    }
}
