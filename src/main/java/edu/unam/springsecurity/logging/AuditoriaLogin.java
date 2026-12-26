package edu.unam.springsecurity.logging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuditoriaLogin {
    @EventListener
    void entro(AuthenticationSuccessEvent e) {
        log.info("login correcto usuario={}", e.getAuthentication().getName());
    }

    /** Sin el usuario: a veces teclean ahi su contrasena. */
    @EventListener
    void fallo(AbstractAuthenticationFailureEvent e) {
        log.warn("login fallido motivo={}", e.getException().getClass().getSimpleName());
    }
}
