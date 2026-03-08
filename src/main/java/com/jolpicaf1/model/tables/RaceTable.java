package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Race;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RaceTable(
    String season,
    String round,
    @JsonProperty("Races") List<Race> races
) {
    public RaceTable {
        races = races == null ? List.of() : List.copyOf(races);
    }
}
