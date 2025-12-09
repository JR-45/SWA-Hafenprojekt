package com.acme.hafen.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import static com.acme.hafen.controller.HafenGetController.API_PATH;

/// Hilfsklasse zur Ermittlung der Basis-URI für Location-Header.
/// Berücksichtigt ggf. ein API-Gateway wie Spring Cloud Gateway oder Kubernetes Ingress.
///
/// @author JRama
@Component
class UriHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger(UriHelper.class);

    private static final String X_FORWARDED_PROTO = "X-Forwarded-Proto";
    private static final String X_FORWARDED_HOST = "x-forwarded-host";
    private static final String X_FORWARDED_PREFIX = "x-forwarded-prefix";
    private static final String HAFEN_PREFIX = "/hafen";

    /// Konstruktor mit package-private Sichtbarkeit für Spring.
    UriHelper() {
    }

    /// Basis-URI ermitteln, z. B. für den Location-Header.
    ///
    /// @param request Das Servlet-Request-Objekt
    /// @return Basis-URI als `java.net.URI`
    URI getBaseUri(final HttpServletRequest request) {
        final var forwardedHost = request.getHeader(X_FORWARDED_HOST);
        if (forwardedHost != null) {
            return getBaseUriForwarded(request, forwardedHost);
        }

        final var uriComponents = ServletUriComponentsBuilder.fromRequestUri(request).build();
        final var baseUri = uriComponents.getScheme() + "://" + uriComponents.getHost() + ':' +
            uriComponents.getPort() + '/' + API_PATH;
        LOGGER.debug("getBaseUri (ohne Forwarding): baseUri={}", baseUri);
        return URI.create(baseUri);
    }

    private URI getBaseUriForwarded(final HttpServletRequest request, final String forwardedHost) {
        final var forwardedProto = request.getHeader(X_FORWARDED_PROTO);
        if (forwardedProto == null) {
            throw new IllegalStateException("Kein '" + X_FORWARDED_PROTO + "' im Header");
        }

        var forwardedPrefix = request.getHeader(X_FORWARDED_PREFIX);
        if (forwardedPrefix == null) {
            LOGGER.trace("getBaseUriForwarded: Kein '{}' im Header", X_FORWARDED_PREFIX);
            forwardedPrefix = HAFEN_PREFIX;
        }

        final var baseUri = forwardedProto + "://" + forwardedHost + forwardedPrefix + '/' + API_PATH;
        LOGGER.debug("getBaseUriForwarded: baseUri={}", baseUri);
        return URI.create(baseUri);
    }
}
