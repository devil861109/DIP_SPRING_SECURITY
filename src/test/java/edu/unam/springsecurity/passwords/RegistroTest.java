package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** EJERCICIO 2: al empezar está en rojo. Corrige Registro hasta que todo quede en verde. */
class RegistroTest {
    private final Registro registro = new Registro();

    @Test
    void quienSeRegistraPuedeEntrar() {
        assertTrue(registro.entrar("secreto123", registro.registrar("secreto123")));
    }

    @Test
    void dosPersonasConLaMismaContrasenaNoSeNotan() {
        assertNotEquals(registro.registrar("secreto123"), registro.registrar("secreto123"));
    }

    @Test
    void elCostoEsDiezOMas() {
        String hash = registro.registrar("secreto123");
        assertTrue(hash.matches("(\\{bcrypt})?\\$2[aby]\\$[123]\\d\\$.*"), "Se guardó: " + hash);
    }
}
