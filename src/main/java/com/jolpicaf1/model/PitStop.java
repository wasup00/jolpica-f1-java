package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PitStop(
    String driverId,
    int lap,
    int stop,
    String time,
    Double duration
) {}
