package edu.unam.springsecurity.passwords;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** EXTRA: ¿qué pasa si entran varias personas a la vez? Nunca se hace en producción. */
class PruebaDeCargaTest {
    private static final int LOGINS_POR_PERSONA = 5;

    @Test
    void variosLoginsALaVez() throws Exception {
        var encoder = new BCryptPasswordEncoder(11);
        String hash = encoder.encode("prueba");
        for (int i = 0; i < 5; i++) encoder.matches("prueba", hash);

        System.out.println("\nbcrypt 11 con " + Runtime.getRuntime().availableProcessors() + " núcleos");
        for (int personas : new int[]{1, 4, 8, 16}) {
            Callable<List<Long>> persona = () -> {
                List<Long> tiempos = new ArrayList<>();
                for (int i = 0; i < LOGINS_POR_PERSONA; i++) {
                    long inicio = System.nanoTime();
                    encoder.matches("prueba", hash);
                    tiempos.add((System.nanoTime() - inicio) / 1_000_000);
                }
                return tiempos;
            };
            ExecutorService hilos = Executors.newFixedThreadPool(personas);
            List<Long> tiempos = new ArrayList<>();
            long inicio = System.nanoTime();
            for (Future<List<Long>> f : hilos.invokeAll(Collections.nCopies(personas, persona))) {
                tiempos.addAll(f.get());
            }
            double segundos = (System.nanoTime() - inicio) / 1e9;
            hilos.shutdown();
            tiempos.sort(null);
            long p95 = tiempos.get((int) Math.ceil(tiempos.size() * 0.95) - 1);
            System.out.printf("  %2d a la vez: p95 %5d ms, %3.0f logins por segundo%n",
                    personas, p95, tiempos.size() / segundos);
        }
    }
}
