package com.acme.hafen.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.Objects;
import java.util.UUID;

/**
 * Repräsentiert den Standort eines Hafens oder Betreibers.
 * Beinhaltet Ort, Postleitzahl, Land und angrenzendes Gewässer.
 */
@Entity
public class Standort {

    @Id
    @GeneratedValue
    private UUID id;

    private String gewaesser;
    private String land;
    private String ort;
    private String plz;

    protected Standort() {
    }

    public Standort(final String gewaesser, final String land, final String ort, final String plz) {
        this.gewaesser = gewaesser;
        this.land = land;
        this.ort = ort;
        this.plz = plz;
    }

    public UUID getId() {
        return id;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public String getGewaesser() {
        return gewaesser;
    }

    public void setGewaesser(final String gewaesser) {
        this.gewaesser = gewaesser;
    }

    public String getLand() {
        return land;
    }

    public void setLand(final String land) {
        this.land = land;
    }

    public String getOrt() {
        return ort;
    }

    public void setOrt(final String ort) {
        this.ort = ort;
    }

    public String getPlz() {
        return plz;
    }

    public void setPlz(final String plz) {
        this.plz = plz;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Standort that && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Standort{" +
            "id=" + id +
            ", gewaesser='" + gewaesser + '\'' +
            ", land='" + land + '\'' +
            ", ort='" + ort + '\'' +
            ", plz='" + plz + '\'' +
            '}';
    }
}
