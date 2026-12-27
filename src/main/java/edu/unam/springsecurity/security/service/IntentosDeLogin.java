package edu.unam.springsecurity.security.service;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cuenta las contraseñas equivocadas de cada correo. Con 5 seguidas, esa cuenta espera 15 minutos.
 * Vive en memoria: se borra al reiniciar y no se comparte entre servidores.
 */
@Component
public class IntentosDeLogin {
    private static final int MAXIMO = 5;
    private static final Duration ESPERA = Duration.ofMinutes(15);

    private final Map<String, Intentos> porCorreo = new ConcurrentHashMap<>();

    record Intentos(int fallos, Instant ultimo) {
        boolean vencido() {
            return ultimo.plus(ESPERA).isBefore(Instant.now());
        }
    }

    @EventListener
    public void fallo(AuthenticationFailureBadCredentialsEvent evento) {
        porCorreo.values().removeIf(Intentos::vencido);
        porCorreo.merge(clave(evento.getAuthentication().getName()), new Intentos(1, Instant.now()),
                (antes, nuevo) -> new Intentos(antes.fallos() + 1, nuevo.ultimo()));
    }

    @EventListener
    public void entro(AuthenticationSuccessEvent evento) {
        porCorreo.remove(clave(evento.getAuthentication().getName()));
    }

    public boolean bloqueado(String correo) {
        Intentos intentos = porCorreo.get(clave(correo));
        return intentos != null && !intentos.vencido() && intentos.fallos() >= MAXIMO;
    }

    private String clave(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
