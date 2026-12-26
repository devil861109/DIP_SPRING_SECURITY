package edu.unam.springsecurity.passwords;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** EJERCICIO 2: hay tres problemas. Uno impide que el login funcione. */
public class Registro {
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    /** Devuelve lo que se guarda en la tabla. */
    public String registrar(String contrasena) {
        return sha256(contrasena);
    }

    /** El login. Esta línea está bien. */
    public boolean entrar(String contrasena, String guardado) {
        return encoder.matches(contrasena, guardado);
    }

    private static String sha256(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
