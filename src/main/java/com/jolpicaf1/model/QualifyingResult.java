package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record QualifyingResult(
    Integer number,
    Integer position,
    @JsonProperty("Driver") Driver driver,
    @JsonProperty("Constructor") Constructor constructor,
    @JsonProperty("Q1") String q1,
    @JsonProperty("Q2") String q2,
    @JsonProperty("Q3") String q3
) {}
