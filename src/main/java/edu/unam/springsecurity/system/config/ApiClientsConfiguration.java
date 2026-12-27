package edu.unam.springsecurity.system.config;

import edu.unam.springsecurity.system.client.PokeApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.registry.ImportHttpServices;

/**
 * PokeAPI usa una interfaz HTTP: su direccion esta en spring.http.serviceclient.pokeapi.
 * Rick and Morty y PetStore siguen con un RestClient cada una, con su direccion en apis.*.
 * Los tiempos de espera de spring.http.clients.* valen para las tres.
 */
@Configuration
@ImportHttpServices(group = "pokeapi", types = PokeApi.class)
public class ApiClientsConfiguration {

    @Bean
    RestClient rickMortyApi(RestClient.Builder builder, @Value("${apis.rickmorty}") String url) {
        return builder.baseUrl(url).build();
    }

    @Bean
    RestClient petStoreApi(RestClient.Builder builder, @Value("${apis.petstore}") String url) {
        return builder.baseUrl(url).build();
    }
}
