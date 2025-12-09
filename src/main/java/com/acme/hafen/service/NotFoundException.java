package com.acme.hafen.service;

import java.io.Serial;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/// RuntimeException, falls kein Hafen gefunden wurde.
public final class NotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1101909572340666200L;

    @Nullable
    private final UUID id;

    @Nullable
    private final Map<String, List<String>> suchkriterien;

    public NotFoundException(final UUID id) {
        super("Kein Hafen mit der ID " + id + " gefunden.");
        this.id = id;
        this.suchkriterien = null;
    }

    public NotFoundException(final Map<String, List<String>> suchkriterien) {
        super("Kein Hafen mit den Suchkriterien gefunden.");
        this.id = null;
        this.suchkriterien = suchkriterien;
    }

    public NotFoundException(final String message) {
        super(message);
        this.id = null;
        this.suchkriterien = null;
    }

    public NotFoundException() {
        super("Kein Hafen gefunden.");
        this.id = null;
        this.suchkriterien = null;
    }

    @Nullable
    public UUID getId() {
        return id;
    }

    @Nullable
    public Map<String, List<String>> getSuchkriterien() {
        return suchkriterien;
    }
}
