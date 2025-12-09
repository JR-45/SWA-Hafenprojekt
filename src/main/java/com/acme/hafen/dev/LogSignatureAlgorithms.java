package com.acme.hafen.dev;

import java.security.Security;
import java.util.Arrays;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

/**
 * Gibt beim Start des Microservices alle verfügbaren Signature-Algorithmen aus.
 * Nur aktiv, wenn das Profil {@code logSignature} gesetzt ist.
 *
 * @author JRama
 */
public interface LogSignatureAlgorithms {
    String SIGNATURE_TYPE = "Signature";
    /**
     * Bean für das Logging aller verfügbaren Signature-Algorithmen.
     *
     * @return ein Listener, der beim ApplicationReadyEvent ausgeführt wird
     */
    @Bean
    @Profile("logSignature")
    default ApplicationListener<ApplicationReadyEvent> logSignatureAlgorithms() {
        final var log = LoggerFactory.getLogger(LogSignatureAlgorithms.class);
        return _ -> Arrays.stream(Security.getProviders())
            .forEach(provider -> provider.getServices().forEach(service -> {
                if (SIGNATURE_TYPE.contentEquals(service.getType())) {
                    log.debug("{}", service.getAlgorithm());
                }
            }));
    }
}
