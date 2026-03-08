package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.StandingsList;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StandingsTable(
    String season,
    @JsonProperty("StandingsLists") List<StandingsList> standingsLists
) {
    public StandingsTable {
        standingsLists = standingsLists == null ? List.of() : List.copyOf(standingsLists);
    }
}
