package com.acme.hafen.service;

import com.acme.hafen.entity.Ankunft;
import com.acme.hafen.entity.Hafen;
import com.acme.hafen.repository.HafenRepository;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HafenWriteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HafenWriteService.class);
    private final HafenRepository repo;

    public HafenWriteService(final HafenRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Optional<Hafen> create(final Hafen hafen) {
        LOGGER.debug("create: {}", hafen);
        if (repo.existsByUnLocode(hafen.getUnLocode())) {
            LOGGER.debug("create: unLocode {} bereits vorhanden", hafen.getUnLocode());
            return Optional.empty();
        }

        // Parent-Referenz setzen
        if (hafen.getAnkuenfte() != null) {
            for (final Ankunft ankunft : hafen.getAnkuenfte()) {
                ankunft.setHafen(hafen);
            }
        }

        return Optional.of(repo.save(hafen));
    }

    @Transactional
    public Optional<Hafen> update(final String unLocode, final Hafen neuerHafen, final int version) {
        LOGGER.debug("update: {}, version={}", unLocode, version);

        final var hafen = repo.findByUnLocode(unLocode)
            .orElseThrow(() -> new IllegalArgumentException("Kein Hafen mit UnLocode " + unLocode));

        if (version != hafen.getVersion()) {
            LOGGER.debug("update: version {} != {}", version, hafen.getVersion());
            return Optional.empty();
        }

        if (!Objects.equals(unLocode, neuerHafen.getUnLocode()) &&
            repo.existsByUnLocode(neuerHafen.getUnLocode())) {
            LOGGER.debug("update: neuer unLocode {} existiert bereits", neuerHafen.getUnLocode());
            return Optional.empty();
        }

        hafen.setName(neuerHafen.getName());
        hafen.setUnLocode(neuerHafen.getUnLocode());
        hafen.setKategorie(neuerHafen.getKategorie());
        hafen.setBaujahr(neuerHafen.getBaujahr());
        hafen.setAnzahlLiegeplaetze(neuerHafen.getAnzahlLiegeplaetze());
        hafen.setFlaecheQm(neuerHafen.getFlaecheQm());
        hafen.setWebsite(neuerHafen.getWebsite());
        hafen.setHafenType(neuerHafen.getHafenType());
        hafen.setNutzungsType(neuerHafen.getNutzungsType());
        hafen.setTerminale(neuerHafen.getTerminale());
        hafen.setStandort(neuerHafen.getStandort());
        hafen.setBetreiber(neuerHafen.getBetreiber());

        // Ankünfte aktualisieren
        hafen.getAnkuenfte().clear();
        if (neuerHafen.getAnkuenfte() != null) {
            for (final Ankunft ankunft : neuerHafen.getAnkuenfte()) {
                ankunft.setHafen(hafen);
                hafen.getAnkuenfte().add(ankunft);
            }
        }

        return Optional.of(repo.save(hafen));
    }

    @Transactional
    public void deleteById(final UUID id) {
        final var hafen = repo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Kein Hafen mit ID: " + id));
        repo.delete(hafen);
    }

    @Transactional
    public void deleteByUnLocode(final String unLocode) {
        final var hafen = repo.findByUnLocode(unLocode)
            .orElseThrow(() -> new IllegalArgumentException("Kein Hafen mit UnLocode: " + unLocode));
        repo.delete(hafen);
    }
}
