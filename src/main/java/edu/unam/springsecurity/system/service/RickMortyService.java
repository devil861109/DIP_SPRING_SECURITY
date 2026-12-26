package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.dto.RickMortyCharacterDTO;
import edu.unam.springsecurity.system.dto.RickMortyCharacterDTO.Info;
import edu.unam.springsecurity.system.dto.RickMortyCharacterDTO.Page;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class RickMortyService {

    private static final Info SIN_MAS_PAGINAS = new Info(0, 1, null, null);

    private final RestClient client;

    public RickMortyService(@Qualifier("rickMortyApi") RestClient client) {
        this.client = client;
    }

    /** Sin resultados si no existe. Si la API falla o no contesta, lanza RestClientException. */
    public Page buscar(String idOrName, int page) {
        String value = idOrName.trim();
        try {
            return value.matches("\\d+") ? porId(value) : porNombre(value, page);
        } catch (HttpClientErrorException.NotFound e) {
            return new Page(SIN_MAS_PAGINAS, List.of());
        }
    }

    private Page porId(String id) {
        RickMortyCharacterDTO personaje = client.get()
                .uri("/character/{id}", id)
                .retrieve()
                .body(RickMortyCharacterDTO.class);
        return new Page(SIN_MAS_PAGINAS, personaje == null ? List.of() : List.of(personaje));
    }

    private Page porNombre(String name, int page) {
        // La primera pagina se pide sin page, igual que antes
        Page pagina = (page > 1
                ? client.get().uri("/character/?name={name}&page={page}", name, page)
                : client.get().uri("/character/?name={name}", name))
                .retrieve()
                .body(Page.class);
        if (pagina == null) return new Page(SIN_MAS_PAGINAS, List.of());
        return pagina.info() == null ? new Page(SIN_MAS_PAGINAS, pagina.results()) : pagina;
    }
}
