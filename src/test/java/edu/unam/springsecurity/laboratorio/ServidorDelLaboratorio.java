package edu.unam.springsecurity.laboratorio;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Publica la carpeta laboratorio en http://localhost:5500, como si fuera otro sitio.
 * En IntelliJ: triángulo verde junto a main. No necesitas instalar nada.
 */
public class ServidorDelLaboratorio {
    public static void main(String[] args) throws IOException {
        Path carpeta = Path.of("laboratorio").toAbsolutePath().normalize();
        if (!Files.isDirectory(carpeta)) {
            throw new IllegalStateException("No encuentro " + carpeta
                    + ". En Run > Edit Configurations, pon la carpeta del proyecto en Working directory.");
        }
        HttpServer servidor = HttpServer.create(new InetSocketAddress(5500), 0);
        servidor.createContext("/", peticion -> {
            Path archivo = carpeta.resolve(peticion.getRequestURI().getPath().substring(1)).normalize();
            boolean existe = archivo.startsWith(carpeta) && Files.isRegularFile(archivo);
            byte[] datos = existe ? Files.readAllBytes(archivo) : "No existe".getBytes();
            peticion.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            peticion.getResponseHeaders().add("Cache-Control", "no-store");
            peticion.sendResponseHeaders(existe ? 200 : 404, datos.length);
            peticion.getResponseBody().write(datos);
            peticion.close();
        });
        servidor.start();
        System.out.println("Laboratorio listo en http://localhost:5500");
        try (var archivos = Files.list(carpeta)) {
            archivos.forEach(a -> System.out.println("  http://localhost:5500/" + a.getFileName()));
        }
    }
}
