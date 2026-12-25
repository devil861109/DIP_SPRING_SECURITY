package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.dto.RickMortyCharacterDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Service
public class RickMortyService {

    private final RestClient client;

    public RickMortyService(@Qualifier("rickMortyApi") RestClient client) {
        this.client = client;
    }

    /** Vacio si no existe. Si la API falla o no contesta, lanza RestClientException. */
    public Optional<RickMortyCharacterDTO> getCharacter(String idOrName) {
        String value = idOrName.trim();
        try {
            return value.matches("\\d+") ? findById(value) : findFirstByName(value);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    private Optional<RickMortyCharacterDTO> findById(String id) {
        return Optional.ofNullable(client.get()
                .uri("/character/{id}", id)
                .retrieve()
                .body(RickMortyCharacterDTO.class));
    }

    private Optional<RickMortyCharacterDTO> findFirstByName(String name) {
        RickMortyCharacterDTO.Page page = client.get()
                .uri("/character/?name={name}", name)
                .retrieve()
                .body(RickMortyCharacterDTO.Page.class);
        return page == null ? Optional.empty() : page.results().stream().findFirst();
    }
}
