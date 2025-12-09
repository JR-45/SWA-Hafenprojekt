package com.acme.hafen.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@NamedEntityGraph(name = Hafen.HAFEN_STANDORT_BETREIBER_GRAPH, attributeNodes = {
    @NamedAttributeNode("standort"),
    @NamedAttributeNode("betreiber")
})
public class Hafen {

    public static final String HAFEN_STANDORT_BETREIBER_GRAPH = "Hafen.standortBetreiber";
    public static final int UNLOCODE_LENGTH = 5;

    @Id
    @Column(name = "unlocode", nullable = false, length = UNLOCODE_LENGTH)
    private String unLocode;

    @Version
    private int version;

    private String name;
    private int kategorie;
    private int baujahr;
    private int anzahlLiegeplaetze;
    private int flaecheQm;

    @Column(nullable = false)
    private URL website;

    @Enumerated(EnumType.STRING)
    private HafenType hafenType;

    @Enumerated(EnumType.STRING)
    private NutzungsType nutzungsType;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> terminale;

    @OneToOne(cascade = ALL, fetch = LAZY, optional = false)
    @JoinColumn(name = "standort_id", unique = true)
    private Standort standort;

    @OneToOne(cascade = ALL, fetch = LAZY, optional = false)
    @JoinColumn(name = "betreiber_id", unique = true)
    private Betreiber betreiber;

    @OneToMany(mappedBy = "hafen", cascade = ALL, orphanRemoval = true, fetch = LAZY)
    @OrderBy("ankunftszeit ASC")
    @JsonIgnore
    private Set<Ankunft> ankuenfte = new LinkedHashSet<>();

    @CreationTimestamp
    private LocalDateTime erstellt;

    @UpdateTimestamp
    private LocalDateTime aktualisiert;

    public Hafen() {
        // Default constructor for JPA
    }

    private Hafen(final Builder builder) {
        this.name = builder.name;
        this.unLocode = builder.unLocode;
        this.kategorie = builder.kategorie;
        this.baujahr = builder.baujahr;
        this.anzahlLiegeplaetze = builder.anzahlLiegeplaetze;
        this.flaecheQm = builder.flaecheQm;
        this.website = builder.website;
        this.hafenType = builder.hafenType;
        this.nutzungsType = builder.nutzungsType;
        this.terminale = builder.terminale;
        this.standort = builder.standort;
        this.betreiber = builder.betreiber;
    }

    public static class Builder {
        private String name;
        private String unLocode;
        private int kategorie;
        private int baujahr;
        private int anzahlLiegeplaetze;
        private int flaecheQm;
        private URL website;
        private HafenType hafenType;
        private NutzungsType nutzungsType;
        private Set<String> terminale;
        private Standort standort;
        private Betreiber betreiber;

        public Builder name(final String newName) {
            this.name = newName;
            return this;
        }

        public Builder unLocode(final String newUnLocode) {
            this.unLocode = newUnLocode;
            return this;
        }

        public Builder kategorie(final int newKategorie) {
            this.kategorie = newKategorie;
            return this;
        }

        public Builder baujahr(final int newBaujahr) {
            this.baujahr = newBaujahr;
            return this;
        }

        public Builder anzahlLiegeplaetze(final int newAnzahlLiegeplaetze) {
            this.anzahlLiegeplaetze = newAnzahlLiegeplaetze;
            return this;
        }

        public Builder flaecheQm(final int newFlaecheQm) {
            this.flaecheQm = newFlaecheQm;
            return this;
        }

        public Builder website(final URL newWebsite) {
            this.website = newWebsite;
            return this;
        }

        public Builder hafenType(final HafenType newHafenType) {
            this.hafenType = newHafenType;
            return this;
        }

        public Builder nutzungsType(final NutzungsType newNutzungsType) {
            this.nutzungsType = newNutzungsType;
            return this;
        }

        public Builder terminale(final Set<String> newTerminale) {
            this.terminale = newTerminale;
            return this;
        }

        public Builder standort(final Standort newStandort) {
            this.standort = newStandort;
            return this;
        }

        public Builder betreiber(final Betreiber newBetreiber) {
            this.betreiber = newBetreiber;
            return this;
        }

        public Hafen build() {
            return new Hafen(this);
        }
    }

    // Getter / Setter bleiben unverändert

    public String getUnLocode() {
        return unLocode;
    }

    public void setUnLocode(final String unLocode) {
        this.unLocode = unLocode;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(final int version) {
        this.version = version;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public int getKategorie() {
        return kategorie;
    }

    public void setKategorie(final int kategorie) {
        this.kategorie = kategorie;
    }

    public int getBaujahr() {
        return baujahr;
    }

    public void setBaujahr(final int baujahr) {
        this.baujahr = baujahr;
    }

    public int getAnzahlLiegeplaetze() {
        return anzahlLiegeplaetze;
    }

    public void setAnzahlLiegeplaetze(final int anzahlLiegeplaetze) {
        this.anzahlLiegeplaetze = anzahlLiegeplaetze;
    }

    public int getFlaecheQm() {
        return flaecheQm;
    }

    public void setFlaecheQm(final int flaecheQm) {
        this.flaecheQm = flaecheQm;
    }

    public URL getWebsite() {
        return website;
    }

    public void setWebsite(final URL website) {
        this.website = website;
    }

    public HafenType getHafenType() {
        return hafenType;
    }

    public void setHafenType(final HafenType hafenType) {
        this.hafenType = hafenType;
    }

    public NutzungsType getNutzungsType() {
        return nutzungsType;
    }

    public void setNutzungsType(final NutzungsType nutzungsType) {
        this.nutzungsType = nutzungsType;
    }

    public Set<String> getTerminale() {
        return terminale;
    }

    public void setTerminale(final Set<String> terminale) {
        this.terminale = terminale;
    }

    public Standort getStandort() {
        return standort;
    }

    public void setStandort(final Standort standort) {
        this.standort = standort;
    }

    public Betreiber getBetreiber() {
        return betreiber;
    }

    public void setBetreiber(final Betreiber betreiber) {
        this.betreiber = betreiber;
    }

    public Set<Ankunft> getAnkuenfte() {
        return ankuenfte;
    }

    public void setAnkuenfte(final Set<Ankunft> ankuenfte) {
        this.ankuenfte = ankuenfte;
    }

    public LocalDateTime getErstellt() {
        return erstellt;
    }

    public void setErstellt(final LocalDateTime erstellt) {
        this.erstellt = erstellt;
    }

    public LocalDateTime getAktualisiert() {
        return aktualisiert;
    }

    public void setAktualisiert(final LocalDateTime aktualisiert) {
        this.aktualisiert = aktualisiert;
    }

    @Override
    public boolean equals(final Object obj) {
        return obj instanceof Hafen hafen && Objects.equals(unLocode, hafen.unLocode);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(unLocode);
    }

    @Override
    public String toString() {
        return "Hafen{" +
            "unLocode='" + unLocode + '\'' +
            ", version=" + version +
            ", name='" + name + '\'' +
            ", kategorie=" + kategorie +
            ", baujahr=" + baujahr +
            ", anzahlLiegeplaetze=" + anzahlLiegeplaetze +
            ", flaecheQm=" + flaecheQm +
            ", website=" + website +
            ", hafenType=" + hafenType +
            ", nutzungsType=" + nutzungsType +
            ", terminale=" + terminale +
            ", erstellt=" + erstellt +
            ", aktualisiert=" + aktualisiert +
            '}';
    }
}
