package edu.unam.springsecurity.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Un RestClient por cada API. Las direcciones estan en application.yml (apis.*)
 * y los tiempos de espera en spring.http.clients.*: Spring Boot los aplica al builder.
 */
@Configuration
@EnableCaching
public class ApiClientsConfiguration {

    @Bean
    RestClient pokeApi(RestClient.Builder builder, @Value("${apis.pokeapi}") String url) {
        return builder.baseUrl(url).build();
    }

    @Bean
    RestClient rickMortyApi(RestClient.Builder builder, @Value("${apis.rickmorty}") String url) {
        return builder.baseUrl(url).build();
    }

    @Bean
    RestClient petStoreApi(RestClient.Builder builder, @Value("${apis.petstore}") String url) {
        return builder.baseUrl(url).build();
    }
}
