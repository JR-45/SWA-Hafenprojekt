package com.acme.hafen.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/// ValueObject für eine Schiffsankunft in einem bestimmten Hafen.
/// Wird z. B. zum Neuanlegen oder Aktualisieren verwendet.
public record AnkunftDTO(

    @NotBlank
    String schiffsname,

    @NotNull
    LocalDateTime ankunftszeit,

    @NotBlank
    String hafenId

) {
}
