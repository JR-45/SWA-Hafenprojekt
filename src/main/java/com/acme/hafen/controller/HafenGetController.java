package com.acme.hafen.controller;

import com.acme.hafen.security.JwtService;
import com.acme.hafen.security.RolleAdmin;
import com.acme.hafen.security.RolleAdminOrUser;
import com.acme.hafen.service.HafenReadService;
import com.c4_soft.springaddons.security.oidc.starter.properties.SpringAddonsOidcProperties;
import io.micrometer.observation.annotation.Observed;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import java.util.Collection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_MODIFIED;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.ok;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping(HafenGetController.API_PATH)
@OpenAPIDefinition(info = @Info(title = "Hafen API", version = "v1"))
@SuppressWarnings({"ClassFanOutComplexity", "java:S1075"})
class HafenGetController {

    static final String API_PATH = "/api";
    static final String UNLOCODE_PATTERN = "[A-Z]{2}[A-Z2-9]{3}";
    private static final String TAG_SUCHEN = "Suchen";

    private static final Logger LOGGER = LoggerFactory.getLogger(HafenGetController.class);

    private final HafenReadService service;
    private final JwtService jwtService;
    private final SpringAddonsOidcProperties oidcProps;
    private final HafenMapper mapper;

    HafenGetController(
        final HafenReadService service,
        final JwtService jwtService,
        final SpringAddonsOidcProperties oidcProps,
        final HafenMapper mapper
    ) {
        this.service = service;
        this.jwtService = jwtService;
        this.oidcProps = oidcProps;
        this.mapper = mapper;
    }

    @EventListener(ApplicationReadyEvent.class)
    void logOidcProperties() {
        LOGGER.info("SpringAddonsOidcProperties: Issuer-URI = {}", oidcProps.getOps().getFirst().getIss());
    }

    @GetMapping(path = "/{unlocode:" + UNLOCODE_PATTERN + "}", produces = APPLICATION_JSON_VALUE)
    @RolleAdminOrUser
    @Observed(name = "get-by-unlocode")
    @Operation(summary = "Suche mit UN/LOCODE", tags = TAG_SUCHEN)
    @ApiResponse(responseCode = "200", description = "Hafen gefunden")
    @ApiResponse(responseCode = "404", description = "Hafen nicht gefunden")
    ResponseEntity<HafenDTO> getByUnLocode(
        @PathVariable final String unlocode,
        @RequestHeader("If-None-Match") @Nullable final String ifNoneMatch,
        final Authentication authentication
    ) {
        if (LOGGER.isTraceEnabled() && authentication instanceof JwtAuthenticationToken token) {
            LOGGER.trace("getByUnLocode: token={}", token.getToken().getClaims());
        }

        final var username = jwtService.getUsername(authentication);
        if (username == null) {
            LOGGER.error("Kein Benutzername im JWT vorhanden");
            return status(UNAUTHORIZED).build();
        }

        final var hafen = service.findByUnLocode(unlocode);
        final var versionStr = "\"" + hafen.getVersion() + "\"";

        if (ifNoneMatch != null && ifNoneMatch.equals(versionStr)) {
            return status(NOT_MODIFIED).build();
        }

        final var dto = mapper.toHafenDTO(hafen);
        return ok().eTag(versionStr).body(dto);
    }

    @GetMapping(produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Alle Häfen paginiert abrufen", tags = TAG_SUCHEN)
    Collection<HafenDTO> get(final Pageable pageable) {
        final var page = service.findAll(pageable);
        return page.stream().map(mapper::toHafenDTO).toList();
    }

    @GetMapping(params = "name", produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Suche nach Name", tags = TAG_SUCHEN)
    Collection<HafenDTO> getByNameParam(@RequestParam final String name, final Pageable pageable) {
        final var haefen = service.findByName(name, pageable);
        if (haefen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kein Hafen mit Name: " + name);
        }
        return haefen.stream().map(mapper::toHafenDTO).toList();
    }

    @GetMapping(path = "/name/{name}", produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Suche per Pfad-Parameter nach Name", tags = TAG_SUCHEN)
    Collection<HafenDTO> getByNamePath(@PathVariable final String name, final Pageable pageable) {
        final var haefen = service.findByName(name, pageable);
        if (haefen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kein Hafen mit Name: " + name);
        }
        return haefen.stream().map(mapper::toHafenDTO).toList();
    }

    @GetMapping(params = "unLocode", produces = APPLICATION_JSON_VALUE)
    @RolleAdmin
    @Operation(summary = "Suche nach UN/LOCODE (Query)", tags = TAG_SUCHEN)
    ResponseEntity<HafenDTO> getByUnLocodeParam(
        @RequestParam final String unLocode,
        @RequestHeader("If-None-Match") @Nullable final String ifNoneMatch,
        final Authentication authentication
    ) {
        return getByUnLocode(unLocode, ifNoneMatch, authentication);
    }
}
