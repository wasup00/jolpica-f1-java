package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RaceResult(
    String number,
    String position,
    String positionText,
    String points,
    @JsonProperty("Driver") Driver driver,
    @JsonProperty("Constructor") Constructor constructor,
    String grid,
    String laps,
    String status,
    @JsonProperty("Time") Time time,
    @JsonProperty("FastestLap") FastestLap fastestLap
) {}
