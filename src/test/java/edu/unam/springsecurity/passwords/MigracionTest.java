package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** EJERCICIO 3: al empezar está en rojo. Corrige Migracion.encoder() hasta que quede en verde. */
class MigracionTest {
    @Test
    void migraUnHashViejo() {
        PasswordEncoder encoder = Migracion.encoder();

        String viejo = "4d186321c1a7f0f354b297e8914ab240"; // MD5 de hola
        assertTrue(encoder.matches("hola", viejo));
        assertTrue(encoder.upgradeEncoding(viejo));

        String nuevo = encoder.encode("hola");
        assertTrue(nuevo.startsWith("{bcrypt}"));
        assertFalse(encoder.upgradeEncoding(nuevo));
    }
}
