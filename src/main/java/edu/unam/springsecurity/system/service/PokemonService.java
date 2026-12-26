package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.dto.PokemonDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Locale;
import java.util.Optional;

@Service
public class PokemonService {

    private final RestClient client;

    public PokemonService(@Qualifier("pokeApi") RestClient client) {
        this.client = client;
    }

    /** Vacio si no existe. Si la API falla o no contesta, lanza RestClientException. */
    @Cacheable(cacheNames = "pokemon", key = "#nameOrId.trim().toLowerCase()")
    public Optional<PokemonDTO> getPokemon(String nameOrId) {
        try {
            return Optional.ofNullable(client.get()
                    .uri("/pokemon/{n}", nameOrId.trim().toLowerCase(Locale.ROOT))
                    .retrieve()
                    .body(PokemonDTO.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}
