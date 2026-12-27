package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.client.PokeApi;
import edu.unam.springsecurity.system.dto.PokemonDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Locale;
import java.util.Optional;

@Service
public class PokemonService {

    private final PokeApi pokeApi;

    public PokemonService(PokeApi pokeApi) {
        this.pokeApi = pokeApi;
    }

    /** Vacio si no existe. Si la API falla o no contesta, lanza RestClientException. */
    public Optional<PokemonDTO> getPokemon(String nameOrId) {
        try {
            return Optional.ofNullable(pokeApi.buscar(nameOrId.trim().toLowerCase(Locale.ROOT)));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}
