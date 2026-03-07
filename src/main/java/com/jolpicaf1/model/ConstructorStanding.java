package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ConstructorStanding(
    String position,
    String positionText,
    String points,
    String wins,
    @JsonProperty("Constructor") Constructor constructor
) {}
