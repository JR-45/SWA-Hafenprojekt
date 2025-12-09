-- Copyright (C) 2024 - present Jeton, Hochschule Karlsruhe
--
-- Lizenz: GNU General Public License, Version 3 oder neuer
--
-- Dieses SQL-Skript erstellt die benötigten Tabellen für das Hafen-Microservice-Projekt.
-- Es nutzt PostgreSQL-spezifische Features wie ENUMs und Tabellenräume.

-- Standorttabelle: Ein Hafen hat genau einen Standort
CREATE TABLE IF NOT EXISTS standort (
                                        id         UUID PRIMARY KEY,
                                        plz        TEXT NOT NULL CHECK (char_length(plz) <= 10),
    ort        TEXT NOT NULL,
    land       TEXT NOT NULL,
    gewaesser  TEXT NOT NULL
    );

-- Betreiber eines Hafens
CREATE TABLE IF NOT EXISTS betreiber (
                                         id         UUID PRIMARY KEY,
                                         email      TEXT NOT NULL,
                                         name       TEXT NOT NULL,
                                         telefon    TEXT NOT NULL,
                                         website    TEXT,
                                         besitzart  TEXT NOT NULL
);

-- Zentrale Hafentabelle
CREATE TABLE IF NOT EXISTS hafen (
                                     unlocode            TEXT PRIMARY KEY CHECK (char_length(unlocode) = 5),
    name                TEXT NOT NULL,
    kategorie           INTEGER NOT NULL CHECK (kategorie BETWEEN 0 AND 9),
    baujahr             INTEGER NOT NULL CHECK (baujahr >= 0),
    anzahl_liegeplaetze INTEGER NOT NULL CHECK (anzahl_liegeplaetze > 0),
    website             TEXT,
    flaeche_qm          INTEGER NOT NULL,
    hafen_type          TEXT NOT NULL, -- angepasst von hafen_typ
    nutzungs_type       TEXT NOT NULL, -- angepasst von nutzungs_typ
    erstellt            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aktualisiert        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version             BIGINT DEFAULT 0,
    standort_id         UUID NOT NULL REFERENCES standort(id) ON DELETE CASCADE,
    betreiber_id        UUID NOT NULL REFERENCES betreiber(id) ON DELETE CASCADE
    );

-- Join-Tabelle für ElementCollection terminale
CREATE TABLE IF NOT EXISTS hafen_terminale (
                                               hafen_unlocode TEXT NOT NULL REFERENCES hafen(unlocode) ON DELETE CASCADE,
    terminale      TEXT NOT NULL
    );

-- Tabelle: Ankunft (1:n Beziehung zu Hafen)
CREATE TABLE IF NOT EXISTS ankunft (
                                       id             UUID PRIMARY KEY,
                                       schiffsname    TEXT NOT NULL,
                                       ankunftszeit   TIMESTAMP NOT NULL CHECK (ankunftszeit >= NOW() - interval '10 years'),
    hafen_unlocode TEXT NOT NULL REFERENCES hafen(unlocode) ON DELETE CASCADE
    );
