package edu.unam.springsecurity.system.service;

import edu.unam.springsecurity.system.dto.PetDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Service
public class PetStoreService {

    private final RestClient client;

    public PetStoreService(@Qualifier("petStoreApi") RestClient client) {
        this.client = client;
    }

    // GET by status
    public List<PetDTO> getByStatus(String status) {
        return client.get()
                .uri("/pet/findByStatus?status={status}", status)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PetDTO>>() {});
    }

    // GET by ID
    public Optional<PetDTO> getById(Long id) {
        try {
            return Optional.ofNullable(client.get()
                    .uri("/pet/{id}", id)
                    .retrieve()
                    .body(PetDTO.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    // CREATE
    public PetDTO create(PetDTO pet) {
        return client.post()
                .uri("/pet")
                .contentType(MediaType.APPLICATION_JSON)
                .body(pet)
                .retrieve()
                .body(PetDTO.class);
    }

    // UPDATE: PUT reemplaza la mascota completa
    public PetDTO update(PetDTO pet) {
        return client.put()
                .uri("/pet")
                .contentType(MediaType.APPLICATION_JSON)
                .body(pet)
                .retrieve()
                .body(PetDTO.class);
    }

    // DELETE: si ya no existe, el resultado es el mismo
    public void delete(Long id) {
        try {
            client.delete()
                    .uri("/pet/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            // ya estaba eliminada
        }
    }
}
