package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RaceResult(
    Integer number,
    Integer position,
    String positionText,
    Double points,
    @JsonProperty("Driver") Driver driver,
    @JsonProperty("Constructor") Constructor constructor,
    Integer grid,
    Integer laps,
    String status,
    @JsonProperty("Time") Time time,
    @JsonProperty("FastestLap") FastestLap fastestLap
) {}
