package edu.unam.springsecurity.passwords;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** EJERCICIO 3: la tabla de un sistema viejo trae MD5 sin prefijo. */
public class Migracion {
    /**
     * Cambia este encoder por uno que lea el MD5 viejo y escriba lo nuevo con {bcrypt}.
     * Pista: DelegatingPasswordEncoder y setDefaultPasswordEncoderForMatches.
     */
    public static PasswordEncoder encoder() {
        return new BCryptPasswordEncoder(12);
    }
}
