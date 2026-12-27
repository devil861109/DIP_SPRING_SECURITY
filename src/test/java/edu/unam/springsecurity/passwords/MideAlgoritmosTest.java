package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.UnaryOperator;

import static org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256;

/**
 * EJERCICIO 1: la contraseña de Ana, guardada con cada algoritmo.
 * Ejecuta un método con su triángulo verde, o toda la clase, y apunta tus números.
 * Cada computadora da distintos.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MideAlgoritmosTest {
    private static final String DE_ANA = "Verano2026";

    @Test
    @Order(1)
    void md5() {
        medir("MD5", clave -> hash("MD5", clave));
    }

    @Test
    @Order(2)
    void sha256() {
        medir("SHA-256", clave -> hash("SHA-256", clave));
    }

    @Test
    @Order(3)
    void bcrypt() {
        var encoder = new BCryptPasswordEncoder(12);
        medir("bcrypt", encoder::encode);
    }

    @Test
    @Order(4)
    void pbkdf2() {
        var encoder = new Pbkdf2PasswordEncoder(
                "", 16, 600_000, PBKDF2WithHmacSHA256);
        medir("PBKDF2", encoder::encode);
    }

    @Test
    @Order(5)
    void scrypt() {
        var encoder = new SCryptPasswordEncoder(
                131_072, 8, 1, 32, 16);
        medir("scrypt", encoder::encode);
    }

    @Test
    @Order(6)
    void argon2id() {
        var encoder = new Argon2PasswordEncoder(
                16, 32, 1, 19_456, 2);
        medir("Argon2id", encoder::encode);
    }

    /** Elige el costo que quede entre 250 y 500 ms en tu computadora. */
    @Test
    @Order(7)
    void costosDeBcrypt() {
        for (int costo = 10; costo <= 14; costo++) {
            var encoder = new BCryptPasswordEncoder(costo);
            medir("bcrypt " + costo, encoder::encode);
        }
    }

    /** El cronómetro. Es el mismo para todos los algoritmos. */
    private static void medir(String nombre, UnaryOperator<String> algoritmo) {
        // Estas cinco no cuentan: Java está arrancando
        for (int i = 0; i < 5; i++) algoritmo.apply(DE_ANA);

        long inicio = System.nanoTime();
        for (int i = 0; i < 10; i++) algoritmo.apply(DE_ANA);
        double ms = (System.nanoTime() - inicio) / 10 / 1_000_000.0;

        String guardado = algoritmo.apply(DE_ANA);
        System.out.printf("%-10s %8.1f ms   %3d caracteres   %s%n", nombre, ms, guardado.length(), guardado);
    }

    /** MD5 y SHA-256 vienen en Java. No se usan para contraseñas: aquí solo se comparan. */
    private static String hash(String algoritmo, String texto) {
        try {
            byte[] bytes = MessageDigest.getInstance(algoritmo).digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
