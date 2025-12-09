/*
 * Copyright (C) 2025 - present Jeton
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.acme.hafen.graphql;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

/// Eine Value-Klasse für Eingabedaten passend zu HafenInput aus dem GraphQL-Schema.
///
/// @author Jeton
/// @param name Name des Hafens
/// @param unLocode UN/LOCODE des Hafens
/// @param gruendung Gründungsdatum
/// @param homepage URL der Homepage
/// @param ankuenfte Ankunftsdaten
@SuppressWarnings("RecordComponentNumber")
public record HafenInput(
    @NotBlank
    @Size(max = NAME_MAX_LENGTH)
    String name,

    @NotBlank
    @Pattern(regexp = UNLOCODE_PATTERN)
    String unLocode,

    @PastOrPresent
    LocalDate gruendung,

    URL homepage,

    @Valid
    List<AnkunftInput> ankuenfte
) {
    static final String UNLOCODE_PATTERN = "[A-Z]{2}[A-Z2-9]{3}";
    static final int NAME_MAX_LENGTH = 50;

    /// Marker-Interface für _Jakarta Validation_: zusätzliche Validierung beim Neuanlegen.
    public interface OnCreate { }
}
