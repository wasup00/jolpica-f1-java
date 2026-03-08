package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Lap(
    Integer number,
    @JsonProperty("Timings") List<LapTiming> timings
) {
    public Lap {
        timings = timings == null ? List.of() : List.copyOf(timings);
    }
}
