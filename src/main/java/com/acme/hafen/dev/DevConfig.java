package com.acme.hafen.dev;

import org.springframework.context.annotation.Profile;
import static com.acme.hafen.dev.DevConfig.DEV;

/**
 * Konfiguration für Entwicklungszwecke, nur aktiv bei gesetztem Profil {@code dev}.
 * Diese Klasse aktiviert zusätzliche Features wie Header-Logging, Flyway-Steuerung
 * und Kubernetes-Simulation im Entwicklungsmodus.
 *
 * @author JRama
 */
@Profile(DEV)
@SuppressWarnings({"ClassNamePrefixedWithPackageName", "HideUtilityClassConstructor"})
public final class DevConfig implements LogRequestHeaders, K8s, Flyway {

    /**
     * Konstante für das Spring-Profil {@code dev}.
     */
    public static final String DEV = "dev";

    /**
     * Konstruktor mit {@code package-private} Sichtbarkeit für Spring.
     */
    DevConfig() {
    }
}
