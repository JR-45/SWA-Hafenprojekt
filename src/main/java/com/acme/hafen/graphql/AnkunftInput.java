package com.acme.hafen.graphql;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/// GraphQL Input-Klasse für Ankunft.
/// Wird in HafenInput verwendet.
public record AnkunftInput(
    @NotBlank
    String schiffsname,

    @NotNull
    @PastOrPresent
    LocalDateTime ankunftszeit,

    @NotBlank
    @Pattern(regexp = UNLOCODE_PATTERN)
    String hafenUnLocode
) {
    static final String UNLOCODE_PATTERN = "[A-Z]{2}[A-Z2-9]{3}";
}
