-- Copyright (C) 2024 - present Jeton, Hochschule Karlsruhe

-- Standortdaten einfügen
INSERT INTO standort (id, plz, ort, land, gewaesser)
VALUES
    (gen_random_uuid(), '20457', 'Hamburg', 'DE', 'Elbe'),
    (gen_random_uuid(), '231-0023', 'Yokohama City', 'JP', 'Pazifik'),
    (gen_random_uuid(), '2000', 'Durrës', 'AL', 'Adria');

-- Betreiber einfügen
INSERT INTO betreiber (id, email, name, telefon, website, besitzart)
VALUES
    (gen_random_uuid(), 'kontakt@hamburg.de', 'Hamburg Port Authority AöR', '+49 40 428470', 'https://www.hamburg-port-authority.de', 'EIGENTUM'),
    (gen_random_uuid(), 'info@yokohamaport.jp', 'Yokohama Port Corporation', '+81 45 1234 5678', 'https://www.yokohamaport.jp', 'EIGENTUM'),
    (gen_random_uuid(), 'info@durresport.al', 'Durres Port Authority', '+355 52 123 456', 'https://www.durresport.al', 'EIGENTUM');

-- Häfen einfügen
INSERT INTO hafen (unlocode, name, kategorie, baujahr, anzahl_liegeplaetze, website, flaeche_qm,
                   hafen_type, nutzungs_type, standort_id, betreiber_id)
VALUES
    ('DEHAM', 'Hamburg', 1, 1189, 80, 'https://www.hafen-hamburg.de', 7200000,
     'CONTAINER', 'FRACHT',
     (SELECT id FROM standort WHERE ort = 'Hamburg'),
     (SELECT id FROM betreiber WHERE name = 'Hamburg Port Authority AöR')),

    ('JPYOK', 'Yokohama', 2, 1859, 60, 'https://www.yokohamaport.jp', 5300000,
     'PASSAGIER', 'MILITAERISCH',
     (SELECT id FROM standort WHERE ort = 'Yokohama City'),
     (SELECT id FROM betreiber WHERE name = 'Yokohama Port Corporation')),

    ('ALDRZ', 'Durres', 3, 1900, 20, 'https://www.durresport.al', 1000000,
     'PASSAGIER', 'INDUSTRIE',
     (SELECT id FROM standort WHERE ort = 'Durrës'),
     (SELECT id FROM betreiber WHERE name = 'Durres Port Authority'));

-- Terminale separat einfügen
INSERT INTO hafen_terminale (hafen_unlocode, terminale)
VALUES
    ('DEHAM', 'Burchardkai'),
    ('DEHAM', 'Tollerort'),
    ('DEHAM', 'Eurogate'),
    ('JPYOK', 'Minami Honmoku'),
    ('JPYOK', 'Osanbashi'),
    ('ALDRZ', 'West Terminal'),
    ('ALDRZ', 'East Terminal');

-- Ankünfte einfügen
INSERT INTO ankunft (id, schiffsname, ankunftszeit, hafen_unlocode)
VALUES
    (gen_random_uuid(), 'MSC Zoe', TIMESTAMP '2025-05-15 14:30:00', 'DEHAM'),
    (gen_random_uuid(), 'Ever Given', TIMESTAMP '2025-05-16 10:15:00', 'DEHAM'),
    (gen_random_uuid(), 'NYK Vega', TIMESTAMP '2025-05-12 07:00:00', 'JPYOK'),
    (gen_random_uuid(), 'Adriatica', TIMESTAMP '2025-05-10 10:15:00', 'ALDRZ');
