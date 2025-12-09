package com.acme.hafen.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.net.URL;
import java.util.Objects;
import java.util.UUID;

/**
 * Repräsentiert den Betreiber eines Hafens mit Besitzart, Kontakt- und Webdaten.
 * Dient der Zuordnung von Besitz und operativer Verantwortung.
 */
@Entity
public class Betreiber {

    @Id
    @GeneratedValue
    private UUID id;

    private String email;
    private String name;
    private String telefon;

    @Column(nullable = false)
    private URL website;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "besitzart_typ")
    private BesitzartType besitzart;

    protected Betreiber() {
    }

    public Betreiber(final String email, final String name,
                     final String telefon, final URL website,
                     final BesitzartType besitzart) {
        this.email = email;
        this.name = name;
        this.telefon = telefon;
        this.website = website;
        this.besitzart = besitzart;
    }

    public UUID getId() {
        return id;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(final String telefon) {
        this.telefon = telefon;
    }

    public URL getWebsite() {
        return website;
    }

    public void setWebsite(final URL website) {
        this.website = website;
    }

    public BesitzartType getBesitzart() {
        return besitzart;
    }

    public void setBesitzart(final BesitzartType besitzart) {
        this.besitzart = besitzart;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Betreiber that && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Betreiber{" +
            "id=" + id +
            ", email='" + email + '\'' +
            ", name='" + name + '\'' +
            ", telefon='" + telefon + '\'' +
            ", website=" + website +
            ", besitzart=" + besitzart +
            '}';
    }
}
