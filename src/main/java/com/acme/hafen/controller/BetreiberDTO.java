package com.acme.hafen.controller;

import com.acme.hafen.entity.BesitzartType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URL;

/// _ValueObject_ für das Neuanlegen oder Ändern eines Betreibers.
/// Wird innerhalb von {@link HafenDTO} verwendet.
public record BetreiberDTO(

    @Email
    @NotBlank
    String email,

    @NotBlank
    String name,

    @NotBlank
    String telefon,

    @NotNull
    URL website,

    @NotNull
    BesitzartType besitzart

) {
}
