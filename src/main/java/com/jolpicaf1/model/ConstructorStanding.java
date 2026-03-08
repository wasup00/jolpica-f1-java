package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ConstructorStanding(
    int position,
    String positionText,
    double points,
    int wins,
    @JsonProperty("Constructor") Constructor constructor
) {}
