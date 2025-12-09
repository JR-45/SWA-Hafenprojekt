package com.acme.hafen.dev;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;

/**
 * Schnittstelle für die Flyway-Migrationsstrategie im {@code dev}-Profil.
 * Ermöglicht das Zurücksetzen und Neuaufbauen der Datenbank während der Entwicklung.
 *
 * @author Jeton Rama
 */
sealed interface Flyway permits DevConfig {

    /**
     * Definiert eine Flyway-Migrationsstrategie für Entwicklungszwecke.
     * Dabei wird die bestehende Datenbank gelöscht und alle Skripte neu ausgeführt.
     *
     * @return die Flyway-Migrationsstrategie
     */
    @Bean
    default FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            // Alle Datenbankobjekte löschen: Tabellen, Indexe, Views usw.
            flyway.clean();

            // Migration ausführen (z. B. V1__create.sql, V2__insert.sql etc.)
            flyway.migrate();
        };
    }
}
