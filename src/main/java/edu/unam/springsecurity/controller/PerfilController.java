package edu.unam.springsecurity.controller;

import edu.unam.springsecurity.service.Perfiles;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/** Aquí no se menciona CSRF: Spring Security revisa el token antes de llegar a este método. */
@Controller
public class PerfilController {
    private final Perfiles perfiles;

    public PerfilController(Perfiles perfiles) {
        this.perfiles = perfiles;
    }

    @GetMapping("/perfil")
    public String perfil(Principal usuario, Model model) {
        model.addAttribute("correo", perfiles.correoDe(usuario.getName()));
        return "perfil";
    }

    @PostMapping("/perfil/correo")
    public String cambiar(Principal usuario, @RequestParam String correo) {
        perfiles.cambiarCorreo(usuario.getName(), correo);
        return "redirect:/perfil";
    }
}
