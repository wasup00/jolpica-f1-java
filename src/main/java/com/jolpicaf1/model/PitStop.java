package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PitStop(
    String driverId,
    Integer lap,
    Integer stop,
    String time,
    Double duration
) {}
