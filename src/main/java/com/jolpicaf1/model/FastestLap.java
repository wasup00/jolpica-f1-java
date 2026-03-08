package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FastestLap(
    Integer rank,
    Integer lap,
    @JsonProperty("Time") Time time,
    @JsonProperty("AverageSpeed") AverageSpeed averageSpeed
) {}
