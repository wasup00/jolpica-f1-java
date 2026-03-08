package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DriverStanding(
    Integer position,
    String positionText,
    Double points,
    Integer wins,
    @JsonProperty("Driver") Driver driver,
    @JsonProperty("Constructors") List<Constructor> constructors
) {}
