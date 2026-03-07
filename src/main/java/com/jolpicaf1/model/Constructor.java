package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Constructor(
    String constructorId,
    String url,
    String name,
    String nationality
) {}
