package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256;

/** EJERCICIO 1: ejecútalo, mira la consola y apunta tus números. Cada computadora da distintos. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MideAlgoritmosTest {
    private static final int CALENTAMIENTO = 5;
    private static final int MEDICIONES = 10;

    @Test
    @Order(1)
    void costosDeBcrypt() {
        System.out.println("\nbcrypt, según el costo");
        for (int costo = 10; costo <= 14; costo++) {
            var encoder = new BCryptPasswordEncoder(costo);
            System.out.printf("  costo %d %6d ms%n", costo, medir(encoder));
        }
        System.out.println("  Elige el que quede entre 250 y 500 ms.");
    }

    @Test
    @Order(2)
    void losCuatroAlgoritmos() {
        System.out.println("\nLos cuatro algoritmos");
        System.out.printf("  %-34s %8s %12s %7s%n", "algoritmo", "tiempo", "memoria", "largo");
        // Cambia el 12 por el costo que elegiste arriba
        fila("bcrypt, costo 12", "4 KB", new BCryptPasswordEncoder(12));
        fila("Argon2id, 19 MB y 2 vueltas", "19 MB", new Argon2PasswordEncoder(16, 32, 1, 19_456, 2));
        fila("PBKDF2, 600 mil vueltas", "casi nada", new Pbkdf2PasswordEncoder("", 16, 600_000, PBKDF2WithHmacSHA256));
        fila("scrypt, N = 131072", "128 MB", new SCryptPasswordEncoder(131_072, 8, 1, 32, 16));
    }

    private static void fila(String nombre, String memoria, PasswordEncoder encoder) {
        String hash = encoder.encode("prueba");
        assertTrue(encoder.matches("prueba", hash));
        System.out.printf("  %-34s %5d ms %12s %7d%n", nombre, medir(encoder), memoria, hash.length());
    }

    /** Las primeras vueltas no cuentan: Java todavía está optimizando el código. */
    private static long medir(PasswordEncoder encoder) {
        for (int i = 0; i < CALENTAMIENTO; i++) encoder.encode("prueba");
        long inicio = System.nanoTime();
        for (int i = 0; i < MEDICIONES; i++) encoder.encode("prueba");
        return (System.nanoTime() - inicio) / MEDICIONES / 1_000_000;
    }
}
