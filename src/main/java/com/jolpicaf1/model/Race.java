package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Race(
    String season,
    String round,
    String url,
    String raceName,
    @JsonProperty("Circuit") Circuit circuit,
    String date,
    String time,
    @JsonProperty("Results") List<RaceResult> results,
    @JsonProperty("QualifyingResults") List<QualifyingResult> qualifyingResults,
    @JsonProperty("SprintResults") List<RaceResult> sprintResults,
    @JsonProperty("Laps") List<Lap> laps,
    @JsonProperty("PitStops") List<PitStop> pitStops
) {
    public Race {
        results = results == null ? List.of() : List.copyOf(results);
        qualifyingResults = qualifyingResults == null ? List.of() : List.copyOf(qualifyingResults);
        sprintResults = sprintResults == null ? List.of() : List.copyOf(sprintResults);
        laps = laps == null ? List.of() : List.copyOf(laps);
        pitStops = pitStops == null ? List.of() : List.copyOf(pitStops);
    }
}
