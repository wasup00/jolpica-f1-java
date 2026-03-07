package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Location(
    @JsonProperty("lat") String lat,
    @JsonProperty("long") String lng,
    String locality,
    String country
) {}
