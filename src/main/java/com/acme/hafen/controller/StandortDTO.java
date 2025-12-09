package com.acme.hafen.controller;

import jakarta.validation.constraints.NotBlank;

/// _ValueObject_ für den geografischen Standort eines Hafens.
/// Wird im Rahmen von POST- und PUT-Requests verwendet.
/// Die Validierung erfolgt mit Jakarta Bean Validation.
public record StandortDTO(

    @NotBlank
    String plz,

    @NotBlank
    String ort,

    @NotBlank
    String land,

    @NotBlank
    String gewaesser

) {
}
