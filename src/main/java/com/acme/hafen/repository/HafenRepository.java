package com.acme.hafen.repository;

import com.acme.hafen.entity.Hafen;
import com.acme.hafen.entity.HafenType;
import com.acme.hafen.entity.NutzungsType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.Nullable;

public interface HafenRepository extends JpaRepository<Hafen, UUID>, JpaSpecificationExecutor<Hafen> {

    // Konstanten für EntityGraph-Attribute
    String BETREIBER = "betreiber";
    String STANDORT = "standort";
    String ANKUENFTE = "ankuenfte";
    String TERMINALE = "terminale";

    // Alle Häfen mit Lazy-Ladevermeidung für Betreiber, Standort, Ankünfte, Terminale laden
    @EntityGraph(attributePaths = {BETREIBER, STANDORT, ANKUENFTE, TERMINALE})
    @Override
    Page<Hafen> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {BETREIBER, STANDORT, ANKUENFTE, TERMINALE})
    @Override
    Page<Hafen> findAll(@Nullable org.springframework.data.jpa.domain.Specification<Hafen> spec, Pageable pageable);

    @EntityGraph(attributePaths = {BETREIBER, STANDORT, ANKUENFTE, TERMINALE})
    Optional<Hafen> findByUnLocode(String unLocode);

    @EntityGraph(attributePaths = {BETREIBER, STANDORT, ANKUENFTE, TERMINALE})
    @Query("""
        SELECT h
        FROM Hafen h
        WHERE lower(h.name) LIKE lower(concat('%', :name, '%'))
        ORDER BY h.name
        """)
    Page<Hafen> findByName(String name, Pageable pageable);

    boolean existsByUnLocode(String unLocode);

    Page<Hafen> findByHafenType(HafenType hafenType, Pageable pageable);

    Page<Hafen> findByNutzungsType(NutzungsType nutzungsType, Pageable pageable);
}
