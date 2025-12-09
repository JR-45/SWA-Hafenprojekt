package com.acme.hafen.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Repräsentiert eine Ankunft eines Schiffs in einem bestimmten Hafen.
 * Enthält Informationen über Zeitpunkt, Schiffsnamen und den Zielhafen.
 */
@Entity
@Table(name = "ankunft")
public class Ankunft {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String schiffsname;

    @Column(nullable = false)
    private LocalDateTime ankunftszeit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hafen_unlocode", referencedColumnName = "unlocode", nullable = false)
    private Hafen hafen;

    protected Ankunft() {
        // JPA Default-Konstruktor
    }

    public Ankunft(final String schiffsname, final LocalDateTime ankunftszeit, final Hafen hafen) {
        this.schiffsname = schiffsname;
        this.ankunftszeit = ankunftszeit;
        this.hafen = hafen;
    }

    public UUID getId() {
        return id;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public String getSchiffsname() {
        return schiffsname;
    }

    public void setSchiffsname(final String schiffsname) {
        this.schiffsname = schiffsname;
    }

    public LocalDateTime getAnkunftszeit() {
        return ankunftszeit;
    }

    public void setAnkunftszeit(final LocalDateTime ankunftszeit) {
        this.ankunftszeit = ankunftszeit;
    }

    public Hafen getHafen() {
        return hafen;
    }

    public void setHafen(final Hafen hafen) {
        this.hafen = hafen;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Ankunft other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }


    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Ankunft{" +
            "id=" + id +
            ", schiffsname='" + schiffsname + '\'' +
            ", ankunftszeit=" + ankunftszeit +
            ", hafen=" + (hafen != null ? hafen.getUnLocode() : "null") +
            '}';
    }
}
