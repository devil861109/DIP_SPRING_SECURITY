package edu.unam.springsecurity.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SecureController {
    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal OidcUser usuario, Model model) {
        model.addAttribute("login", usuario.getPreferredUsername());
        model.addAttribute("nombre", usuario.getFullName());
        model.addAttribute("correo", usuario.getEmail());
        return "perfil";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}
