package edu.unam.springsecurity.passwords;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Lo que tenía mal:
 * 1. Guardaba con SHA-256 y comparaba con bcrypt: nadie podía entrar.
 * 2. SHA-256 sin sal es rápido y deja ver las contraseñas repetidas.
 * 3. El costo 4 es el mínimo. Pon el que mediste.
 */
public class Registro {
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(12);

    /** Devuelve lo que se guarda en la tabla. */
    public String registrar(String contrasena) {
        return encoder.encode(contrasena);
    }

    public boolean entrar(String contrasena, String guardado) {
        return encoder.matches(contrasena, guardado);
    }
}
