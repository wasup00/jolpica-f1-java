package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Status(
    int statusId,
    int count,
    String status
) {}
