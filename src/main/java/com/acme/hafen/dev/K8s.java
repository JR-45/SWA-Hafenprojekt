package com.acme.hafen.dev;

import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnCloudPlatform;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import static org.springframework.boot.cloud.CloudPlatform.KUBERNETES;
import static org.springframework.context.annotation.Bean.Bootstrap.BACKGROUND;

/**
 * Schnittstelle zur Protokollierung, wenn Kubernetes als Plattform erkannt wird.
 * Wird im {@code dev}-Profil verwendet.
 *
 * @author Jeton Rama
 */
@SuppressWarnings("PMD.ShortClassName")
sealed interface K8s permits DevConfig {

    /**
     * Listener-Bean, die eine Log-Ausgabe erzeugt, wenn die Anwendung unter Kubernetes läuft.
     *
     * @return Listener für {@link ApplicationReadyEvent}, um Kubernetes im Log zu melden.
     */
    @Bean(bootstrap = BACKGROUND)
    @ConditionalOnCloudPlatform(KUBERNETES)
    default ApplicationListener<ApplicationReadyEvent> detectK8s() {
        return event ->
            LoggerFactory.getLogger(K8s.class)
                .debug("Cloud-Plattform erkannt: Kubernetes");
    }
}
