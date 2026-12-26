package edu.unam.springsecurity.security;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Envuelve al encoder real y mide cuánto tarda cada login. No guarda ninguna contraseña. */
public class EncoderMedido implements PasswordEncoder {
    private final PasswordEncoder real;
    private final Timer reloj;

    public EncoderMedido(PasswordEncoder real, MeterRegistry registro) {
        this.real = real;
        this.reloj = registro.timer("password.matches");
    }

    @Override
    public boolean matches(CharSequence escrita, String hash) {
        return reloj.record(() -> real.matches(escrita, hash));
    }

    @Override
    public String encode(CharSequence escrita) {
        return real.encode(escrita);
    }

    /** Si falta este método, Spring deja de renovar los hashes viejos sin avisar. */
    @Override
    public boolean upgradeEncoding(String hash) {
        return real.upgradeEncoding(hash);
    }
}
