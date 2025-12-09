package com.acme.hafen.graphql;

import com.acme.hafen.entity.Ankunft;
import com.acme.hafen.entity.Hafen;
import org.mapstruct.AnnotateWith;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import static org.mapstruct.NullValueMappingStrategy.RETURN_DEFAULT;

@Mapper(nullValueIterableMappingStrategy = RETURN_DEFAULT, componentModel = "spring")
@AnnotateWith(ExcludeFromJacocoGeneratedReport.class)
interface HafenInputMapper {

    @Mapping(target = "version", ignore = true)
    @Mapping(target = "erstellt", ignore = true)
    @Mapping(target = "aktualisiert", ignore = true)
    @Mapping(target = "kategorie", ignore = true)
    @Mapping(target = "baujahr", ignore = true)
    @Mapping(target = "anzahlLiegeplaetze", ignore = true)
    @Mapping(target = "flaecheQm", ignore = true)
    @Mapping(target = "website", ignore = true)
    @Mapping(target = "hafenType", ignore = true)
    @Mapping(target = "nutzungsType", ignore = true)
    @Mapping(target = "terminale", ignore = true)
    @Mapping(target = "standort", ignore = true)
    @Mapping(target = "betreiber", ignore = true)
    Hafen toHafen(HafenInput input);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hafen", ignore = true)
    Ankunft toAnkunft(AnkunftInput input);
}
