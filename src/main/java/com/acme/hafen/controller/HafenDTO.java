package com.acme.hafen.controller;

import com.acme.hafen.entity.HafenType;
import com.acme.hafen.entity.NutzungsType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URL;
import java.util.List;

/// _ValueObject_ für das Neuanlegen oder Ändern eines Hafens.
/// Enthält eingebettete Objekte für Betreiber, Standort und optional Ankünfte.
@SuppressWarnings("checkstyle:RecordComponentNumber")
public record HafenDTO(

    @NotBlank
    String name,

    @NotBlank
    String unLocode,

    @Min(0)
    int kategorie,

    @Min(BAUJAHR_MIN) @Max(BAUJAHR_MAX)
    int baujahr,

    @Min(1)
    int anzahlLiegeplaetze,

    @Min(1)
    int flaecheQm,

    @NotNull
    URL website,

    @NotNull
    HafenType hafenType,

    @NotNull
    NutzungsType nutzungsType,

    @NotNull @Size(min = 1)
    List<@NotBlank String> terminale,

    @Valid @NotNull
    StandortDTO standort,

    @Valid @NotNull
    BetreiberDTO betreiber,

    @Valid
    List<AnkunftDTO> ankuenfte

) {
    /** Frühester sinnvoller Wert für Baujahr. */
    public static final int BAUJAHR_MIN = 0;

    /** Spätester sinnvoller Wert für Baujahr. */
    public static final int BAUJAHR_MAX = 2100;

    /** Validierungsgruppe für Neuanlage eines Hafens. */
    public interface OnCreate { }
}
