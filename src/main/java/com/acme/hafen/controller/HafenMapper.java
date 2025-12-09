package com.acme.hafen.controller;

import com.acme.hafen.entity.Ankunft;
import com.acme.hafen.entity.Betreiber;
import com.acme.hafen.entity.Hafen;
import com.acme.hafen.entity.Standort;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import static org.mapstruct.NullValueMappingStrategy.RETURN_DEFAULT;

/// Mapper für DTO ↔ Entity Konvertierung rund um die Ressource „Hafen“.
/// Wird von Spring automatisch injiziert.
///
/// - DTO → Entity: z. B. in POST/PUT für persistierbare Objekte
/// - Entity → DTO: z. B. in GET für API-Antwort
///
@Mapper(
    componentModel = "spring",
    nullValueIterableMappingStrategy = RETURN_DEFAULT,
    nullValueMappingStrategy = RETURN_DEFAULT
)
interface HafenMapper {

    String BETREIBER = "betreiber";

    // ======================
    //         DTO → Entity
    // ======================

    @Mappings({
        @Mapping(target = "version", ignore = true),
        @Mapping(target = "erstellt", ignore = true),
        @Mapping(target = "aktualisiert", ignore = true),
        @Mapping(target = "name", source = "name"),
        @Mapping(target = "unLocode", source = "unLocode"),
        @Mapping(target = "kategorie", source = "kategorie"),
        @Mapping(target = "baujahr", source = "baujahr"),
        @Mapping(target = "anzahlLiegeplaetze", source = "anzahlLiegeplaetze"),
        @Mapping(target = "website", source = "website"),
        @Mapping(target = "flaecheQm", source = "flaecheQm"),
        @Mapping(target = "hafenType", source = "hafenType"),
        @Mapping(target = "nutzungsType", source = "nutzungsType"),
        @Mapping(target = "terminale", source = "terminale"),
        @Mapping(target = "standort", source = "standort"),
        @Mapping(target = BETREIBER, source = BETREIBER),
        @Mapping(target = "ankuenfte", source = "ankuenfte")
    })
    Hafen toHafen(HafenDTO dto);

    @Mapping(target = "id", ignore = true)
    Standort toStandort(StandortDTO dto);

    @Mapping(target = "id", ignore = true)
    Betreiber toBetreiber(BetreiberDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hafen", ignore = true)
    Ankunft toAnkunft(AnkunftDTO dto);

    // Überladung direkt nach der ersten Methode platzieren
    default Ankunft toAnkunft(final AnkunftDTO dto, final Hafen hafen) {
        final Ankunft ankunft = toAnkunft(dto);
        ankunft.setHafen(hafen);
        return ankunft;
    }

    List<Ankunft> toAnkuenfte(List<AnkunftDTO> dtos);

    // ======================
    //         Entity → DTO
    // ======================

    HafenDTO toHafenDTO(Hafen hafen);

    StandortDTO toStandortDTO(Standort standort);

    BetreiberDTO toBetreiberDTO(Betreiber betreiber);

    @Mapping(target = "hafenId", source = "hafen.unLocode")
    AnkunftDTO toAnkunftDTO(Ankunft ankunft);

    List<AnkunftDTO> toAnkuenfteDTO(List<Ankunft> ankuenfte);
}
