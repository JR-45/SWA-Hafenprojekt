-- Copyright (C) 2024 - present Jeton, Hochschule Karlsruhe
--
-- Dieses Skript erstellt zusätzliche Indexe für das Hafen-Microservice-Projekt.
-- Sie verbessern die Performance bei häufigen Suchanfragen (z. B. nach Name, PLZ, Betreiber).

-- Index auf PLZ zur schnelleren Standortsuche
CREATE INDEX IF NOT EXISTS standort_plz_idx ON standort(plz);

-- Index auf Ort
CREATE INDEX IF NOT EXISTS standort_ort_idx ON standort(ort);

-- Index auf Hafenname für schnelle Volltextsuche
CREATE INDEX IF NOT EXISTS hafen_name_idx ON hafen(name);

-- Index auf UN/LOCODE (wird zusätzlich durch UNIQUE abgesichert)
CREATE INDEX IF NOT EXISTS hafen_unlocode_idx ON hafen(unlocode);

-- Index auf Schiffsname in Ankunft
CREATE INDEX IF NOT EXISTS ankunft_schiffsname_idx ON ankunft(schiffsname);

-- Index auf Ankunftszeit für zeitorientierte Sortierung (z. B. nächste Ankünfte)
CREATE INDEX IF NOT EXISTS ankunft_ankunftszeit_idx ON ankunft(ankunftszeit);

-- Index auf Betreibername für Auswertungen und Filter
CREATE INDEX IF NOT EXISTS betreiber_name_idx ON betreiber(name);
