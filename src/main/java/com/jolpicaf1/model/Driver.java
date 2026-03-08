package com.jolpicaf1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Driver(
    String driverId,
    Integer permanentNumber,
    String code,
    String url,
    String givenName,
    String familyName,
    String dateOfBirth,
    String nationality
) {}
