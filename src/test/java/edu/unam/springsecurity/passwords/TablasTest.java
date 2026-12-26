package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256;

/** Comprueba lo que dicen los comentarios de db/passwords_demo.sql. Ya está en verde. */
class TablasTest {
    private static final List<String> ESCRITAS = List.of("Verano2026", "Verano2026", "hola", "admin123");
    private static final PasswordEncoder BCRYPT = new BCryptPasswordEncoder(11);

    private static Connection base;

    @BeforeAll
    static void cargar() throws Exception {
        base = VerTablas.abrir();
    }

    @AfterAll
    static void cerrar() throws Exception {
        base.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"mala_1_texto_plano", "mala_2_base64", "mala_3_cifrada", "mala_4_md5", "mala_5_sal_fija"})
    void enLasMalasSeNotaQueAnaYLuisUsanLaMisma(String tabla) throws Exception {
        List<String> guardadas = VerTablas.contrasenas(base, tabla);
        assertEquals(guardadas.get(0), guardadas.get(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"buena_1_bcrypt", "buena_2_con_prefijo", "buena_4_pepper", "buena_5_completa"})
    void enLasBuenasNoSeNota(String tabla) throws Exception {
        List<String> guardadas = VerTablas.contrasenas(base, tabla);
        assertNotEquals(guardadas.get(0), guardadas.get(1));
    }

    @Test
    void conLaColumnaCortaNadieEntra() throws Exception {
        List<String> guardadas = VerTablas.contrasenas(base, "mala_6_columna_corta");
        for (int i = 0; i < 4; i++) assertFalse(BCRYPT.matches(ESCRITAS.get(i), guardadas.get(i)));
    }

    @Test
    void enLasBuenasTodosEntran() throws Exception {
        todosEntran("buena_1_bcrypt", BCRYPT);
        todosEntran("buena_2_con_prefijo", conPrefijo());
        todosEntran("buena_3_migracion", conPrefijo());
        todosEntran("buena_4_pepper", new PepperPasswordEncoder(BCRYPT, "pepper-de-ejemplo"));
        todosEntran("buena_5_completa", conPrefijo());
    }

    @Test
    void sinElPepperNadieEntra() throws Exception {
        assertFalse(BCRYPT.matches("Verano2026", VerTablas.contrasenas(base, "buena_4_pepper").get(0)));
    }

    private static void todosEntran(String tabla, PasswordEncoder encoder) throws Exception {
        List<String> guardadas = VerTablas.contrasenas(base, tabla);
        for (int i = 0; i < 4; i++) assertTrue(encoder.matches(ESCRITAS.get(i), guardadas.get(i)), tabla + ", fila " + (i + 1));
    }

    private static PasswordEncoder conPrefijo() {
        var encoder = new DelegatingPasswordEncoder("bcrypt", Map.of(
                "bcrypt", BCRYPT,
                "argon2", new Argon2PasswordEncoder(16, 32, 1, 19_456, 2),
                "pbkdf2", new Pbkdf2PasswordEncoder("", 16, 600_000, PBKDF2WithHmacSHA256),
                "scrypt", new SCryptPasswordEncoder(131_072, 8, 1, 32, 16)));
        encoder.setDefaultPasswordEncoderForMatches(new MessageDigestPasswordEncoder("MD5"));
        return encoder;
    }
}
