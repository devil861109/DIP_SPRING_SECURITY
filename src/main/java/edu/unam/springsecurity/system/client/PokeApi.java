package edu.unam.springsecurity.system.client;

import edu.unam.springsecurity.system.dto.PokemonDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/**
 * Lo que sabe hacer PokeAPI, escrito como interfaz. No hay clase que la implemente:
 * Spring la crea al arrancar y por dentro usa RestClient.
 */
public interface PokeApi {

    @GetExchange("/pokemon/{nombre}")
    PokemonDTO buscar(@PathVariable String nombre);
}
