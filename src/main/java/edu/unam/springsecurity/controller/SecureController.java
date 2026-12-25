package edu.unam.springsecurity.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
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
    public String perfil(@AuthenticationPrincipal OAuth2User usuario, Model model) {
        model.addAttribute("login", usuario.getAttribute("login"));
        model.addAttribute("nombre", usuario.getAttribute("name"));
        model.addAttribute("foto", usuario.getAttribute("avatar_url"));
        return "perfil";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}
