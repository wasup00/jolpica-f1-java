package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Location(
    @JsonProperty("lat") Double lat,
    @JsonProperty("long") Double lng,
    String locality,
    String country
) {}
