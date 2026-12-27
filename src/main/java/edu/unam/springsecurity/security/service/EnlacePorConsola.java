package edu.unam.springsecurity.security.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.web.authentication.ott.OneTimeTokenGenerationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Entrega el enlace de un solo uso. Aquí sale en la consola para no configurar un correo.
 * En un sistema real se manda por correo y nunca se escribe en el log: quien lo tenga, entra.
 */
@Slf4j
@Component
public class EnlacePorConsola implements OneTimeTokenGenerationSuccessHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, OneTimeToken token)
            throws IOException {
        log.info("SOLO PARA CLASE. Enlace para {}: http://localhost:{}/login/ott?token={}",
                token.getUsername(), request.getServerPort(), token.getTokenValue());
        response.sendRedirect(request.getContextPath() + "/login?enviado");
    }
}
