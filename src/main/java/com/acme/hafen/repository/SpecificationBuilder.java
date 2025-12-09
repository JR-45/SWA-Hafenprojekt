package com.acme.hafen.repository;

import com.acme.hafen.entity.Hafen;
import com.acme.hafen.entity.HafenType;
import com.acme.hafen.entity.Hafen_;
import com.acme.hafen.entity.NutzungsType;
import com.acme.hafen.entity.Standort_;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class SpecificationBuilder {
    private static final Logger LOGGER = LoggerFactory.getLogger(SpecificationBuilder.class);

    private final Map<String, Function<String, Specification<Hafen>>> specHandlers = Map.of(
        "name", this::name,
        "unLocode", this::unLocode,
        "kategorie", this::kategorie,
        "hafenType", this::hafenType,
        "nutzungsType", this::nutzungsType,
        "plz", this::plz,
        "ort", this::ort
    );

    SpecificationBuilder() {
    }

    @Nullable
    public Specification<Hafen> build(final Map<String, ? extends List<String>> suchkriterien) {
        LOGGER.debug("build: suchkriterien={}", suchkriterien);
        if (suchkriterien.isEmpty()) {
            return null;
        }

        final var specs = suchkriterien.entrySet().stream()
            .map(this::toSpecification)
            .filter(spec -> spec != null)
            .toList();

        return specs.isEmpty() ? null : Specification.allOf(specs);
    }

    @Nullable
    private Specification<Hafen> toSpecification(final Map.Entry<String, ? extends List<String>> entry) {
        final List<String> values = entry.getValue();
        if (values == null || values.isEmpty() || values.getFirst() == null) {
            return null;
        }

        final String key = entry.getKey();
        final String value = values.getFirst();

        final Function<String, Specification<Hafen>> handler = specHandlers.get(key);
        return handler != null ? handler.apply(value) : null;
    }

    private Specification<Hafen> name(final String name) {
        return (root, _, builder) ->
            builder.like(builder.lower(root.get(Hafen_.name)), "%" + name.toLowerCase(Locale.ROOT) + "%");
    }

    private Specification<Hafen> unLocode(final String code) {
        return (root, _, builder) ->
            builder.equal(builder.lower(root.get(Hafen_.unLocode)), code.toLowerCase(Locale.ROOT));
    }

    @Nullable
    private Specification<Hafen> kategorie(final String value) {
        try {
            final int kategorie = Integer.parseInt(value);
            return (root, _, builder) -> builder.equal(root.get(Hafen_.kategorie), kategorie);
        } catch (NumberFormatException e) {
            LOGGER.warn("Ungültige Kategorie: {}", value);
            return null;
        }
    }

    @Nullable
    private Specification<Hafen> hafenType(final String value) {
        try {
            return (root, _, builder) ->
                builder.equal(root.get(Hafen_.hafenType), HafenType.valueOf(value));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Ungültiger HafenType: {}", value);
            return null;
        }
    }

    @Nullable
    private Specification<Hafen> nutzungsType(final String value) {
        try {
            return (root, _, builder) ->
                builder.equal(root.get(Hafen_.nutzungsType), NutzungsType.valueOf(value));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Ungültiger NutzungsType: {}", value);
            return null;
        }
    }

    private Specification<Hafen> plz(final String prefix) {
        return (root, _, builder) ->
            builder.like(root.get(Hafen_.standort).get(Standort_.plz), prefix + '%');
    }

    private Specification<Hafen> ort(final String prefix) {
        return (root, _, builder) ->
            builder.like(
                builder.lower(root.get(Hafen_.standort).get(Standort_.ort)),
                prefix.toLowerCase(Locale.ROOT) + '%'
            );
    }
}
