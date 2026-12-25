package edu.unam.springsecurity.system.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Solo los datos que muestra la pagina. PokeAPI manda muchos mas y se ignoran. */
public record PokemonDTO(int id, String name, int height, int weight, Sprites sprites,
                         List<TypeSlot> types, List<AbilitySlot> abilities,
                         List<MoveSlot> moves, List<StatSlot> stats) {

    /** Casi todo en PokeAPI es un nombre dentro de otro objeto. */
    public record NamedResource(String name) {}

    public record Sprites(@JsonProperty("front_default") String frontDefault,
                          @JsonProperty("front_shiny") String frontShiny) {}

    public record TypeSlot(NamedResource type) {}

    public record AbilitySlot(NamedResource ability, @JsonProperty("is_hidden") boolean hidden) {}

    public record MoveSlot(NamedResource move) {}

    public record StatSlot(@JsonProperty("base_stat") int baseStat, NamedResource stat) {}
}
