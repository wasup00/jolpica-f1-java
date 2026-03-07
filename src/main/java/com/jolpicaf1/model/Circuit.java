package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Circuit(
    String circuitId,
    String url,
    String circuitName,
    @JsonProperty("Location") Location location
) {}
