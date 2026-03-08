package com.jolpicaf1.model.tables;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jolpicaf1.model.Circuit;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CircuitTable(
    String season,
    String circuitId,
    @JsonProperty("Circuits") List<Circuit> circuits
) {
    public CircuitTable {
        circuits = circuits == null ? List.of() : List.copyOf(circuits);
    }
}
