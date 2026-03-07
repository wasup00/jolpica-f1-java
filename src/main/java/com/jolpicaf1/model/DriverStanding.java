package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DriverStanding(
    String position,
    String positionText,
    String points,
    String wins,
    @JsonProperty("Driver") Driver driver,
    @JsonProperty("Constructors") List<Constructor> constructors
) {}
