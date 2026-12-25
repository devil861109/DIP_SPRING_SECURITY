package edu.unam.springsecurity.system.dto;

import java.util.List;

public record RickMortyCharacterDTO(int id, String name, String status, String species, String gender,
                                    Place origin, Place location, String image, List<String> episode) {

    public record Place(String name) {}

    /** La busqueda por nombre responde una pagina con varios personajes. */
    public record Page(List<RickMortyCharacterDTO> results) {}
}
