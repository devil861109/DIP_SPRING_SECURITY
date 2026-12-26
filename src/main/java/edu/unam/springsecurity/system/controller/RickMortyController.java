package edu.unam.springsecurity.system.controller;

import edu.unam.springsecurity.system.service.RickMortyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RickMortyController {

    @Autowired
    private RickMortyService service;

    @GetMapping("/rickmorty")
    public String mostrarPersonaje(
            @RequestParam(required = false) String personaje,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        if (personaje != null && !personaje.isBlank()) {
            try {
                var pagina = service.buscar(personaje, page);
                model.addAttribute("personajes", pagina.results());
                model.addAttribute("info", pagina.info());
                model.addAttribute("busqueda", personaje);
                model.addAttribute("page", page);
                if (pagina.results().isEmpty()) model.addAttribute("error", "Personaje no encontrado");
            } catch (RestClientException e) {
                model.addAttribute("error", "La API no responde. Intenta más tarde.");
            }
        }

        return "rickmorty";
    }
}
