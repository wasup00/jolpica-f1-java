package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FastestLap(
    String rank,
    String lap,
    @JsonProperty("Time") Time time,
    @JsonProperty("AverageSpeed") AverageSpeed averageSpeed
) {}
