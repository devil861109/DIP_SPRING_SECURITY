package edu.unam.springsecurity.system.controller;

import edu.unam.springsecurity.system.service.PokemonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PokemonController {

    @Autowired
    private PokemonService pokemonService;

    @GetMapping("/pokemon")
    public String mostrarPokemon(
            @RequestParam(required = false) String nombre,
            Model model) {

        if (nombre != null && !nombre.isBlank()) {
            try {
                pokemonService.getPokemon(nombre).ifPresentOrElse(
                        pokemon -> model.addAttribute("pokemon", pokemon),
                        () -> model.addAttribute("error", "Pokémon no encontrado"));
            } catch (RestClientException e) {
                model.addAttribute("error", "PokéAPI no responde. Intenta más tarde.");
            }
        }
        return "pokemon";
    }
}
