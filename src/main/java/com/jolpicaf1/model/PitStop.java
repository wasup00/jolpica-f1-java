package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PitStop(
    String driverId,
    String lap,
    String stop,
    String time,
    String duration
) {}
