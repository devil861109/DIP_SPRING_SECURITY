package edu.unam.springsecurity.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Guarda en memoria el correo de cada usuario. Se borra al reiniciar. */
@Service
public class Perfiles {
    private final Map<String, String> correos = new ConcurrentHashMap<>();

    public String correoDe(String usuario) {
        return correos.getOrDefault(usuario, usuario + "@unam.mx");
    }

    public void cambiarCorreo(String usuario, String correo) {
        correos.put(usuario, correo);
    }
}
