package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LapTiming(
    String driverId,
    String position,
    String time
) {}
