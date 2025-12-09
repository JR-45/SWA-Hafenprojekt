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
package com.acme.hafen.service;

import com.acme.hafen.entity.Hafen;
import com.acme.hafen.repository.HafenRepository;
import io.micrometer.observation.annotation.Observed;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// Anwendungslogik für Häfen.
///
/// Schreiboperationen werden mit Transaktionen durchgeführt und Lese-Operationen mit Readonly-Transaktionen.
@Service
@Transactional(readOnly = true)
public class HafenReadService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HafenReadService.class);

    private final HafenRepository repo;

    public HafenReadService(final HafenRepository repo) {
        this.repo = repo;
    }

    /// Alle Häfen paginiert abrufen
    public Page<Hafen> findAll(final Pageable pageable) {
        LOGGER.debug("findAll: pageable={}", pageable);
        return repo.findAll(pageable);
    }

    /// Häfen per Name suchen
    public Page<Hafen> findByName(final String name, final Pageable pageable) {
        LOGGER.debug("findByName: name={}, pageable={}", name, pageable);
        final var haefen = repo.findByName(name, pageable);
        if (haefen.isEmpty()) {
            throw new NotFoundException(name);
        }
        return haefen;
    }

    /// Hafen per UN/LOCODE suchen
    @Observed(name = "find-by-unlocode")
    public @NonNull Hafen findByUnLocode(final String unLocode) {
        LOGGER.debug("findByUnLocode: {}", unLocode);
        return repo.findByUnLocode(unLocode)
            .orElseThrow(() -> new NotFoundException(unLocode));
    }

    /// Hafen per ID suchen
    @Observed(name = "find-by-id")
    public @NonNull Hafen findById(final UUID id) {
        LOGGER.debug("findById: {}", id);
        return repo.findById(id)
            .orElseThrow(() -> new NotFoundException(id));
    }

    /// Häfen anhand dynamischer Suchkriterien finden
    public Page<Hafen> find(final Map<String, List<String>> suchkriterien, final Pageable pageable) {
        LOGGER.debug("find: suchkriterien={}, pageable={}", suchkriterien, pageable);

        if (suchkriterien.containsKey("name")) {
            final var name = suchkriterien.get("name").get(0);
            return findByName(name, pageable);
        }

        return findAll(pageable);
    }
}
