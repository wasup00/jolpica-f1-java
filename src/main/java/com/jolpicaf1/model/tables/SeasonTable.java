package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Season;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SeasonTable(
    @JsonProperty("Seasons") List<Season> seasons
) {
    public SeasonTable {
        seasons = seasons == null ? List.of() : List.copyOf(seasons);
    }
}
