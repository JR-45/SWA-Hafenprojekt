package com.acme.hafen.dev;

import org.springframework.context.annotation.Bean;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

/**
 * Filter zur Protokollierung eingehender HTTP-Anfragen.
 * Gibt insbesondere die Request-Header sowie die Query-Parameter aus.
 * Wird im Entwicklungsprofil verwendet.
 *
 * @author Jeton Rama
 */
sealed interface LogRequestHeaders permits DevConfig {

    /**
     * Bean für einen Logging-Filter, der HTTP-Header und Query-Strings protokolliert.
     *
     * @return ein konfigurierter {@link CommonsRequestLoggingFilter}
     */
    @Bean
    default CommonsRequestLoggingFilter logRequestFilter() {
        final var filter = new CommonsRequestLoggingFilter();
        filter.setIncludeQueryString(true);
        filter.setIncludeHeaders(true);
        return filter;
    }
}
