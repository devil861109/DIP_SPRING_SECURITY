package edu.unam.springsecurity.passwords;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

public class Migracion {
    /** Lee el MD5 viejo y escribe lo nuevo con {bcrypt}. */
    public static PasswordEncoder encoder() {
        var encoder = new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder(12)));
        // MessageDigestPasswordEncoder sale tachado a propósito: aquí solo lee lo viejo, nunca escribe
        encoder.setDefaultPasswordEncoderForMatches(new MessageDigestPasswordEncoder("MD5"));
        return encoder;
    }
}
