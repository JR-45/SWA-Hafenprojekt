package com.acme.hafen.controller;

import com.acme.hafen.controller.HafenDTO.OnCreate;
import com.acme.hafen.service.HafenWriteService;
import com.acme.hafen.service.VersionOutdatedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.groups.Default;
import java.net.URI;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import static com.acme.hafen.controller.HafenGetController.API_PATH;
import static com.acme.hafen.controller.HafenGetController.UNLOCODE_PATTERN;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.PRECONDITION_FAILED;
import static org.springframework.http.HttpStatus.PRECONDITION_REQUIRED;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.ResponseEntity.created;
import static org.springframework.http.ResponseEntity.noContent;

@Controller
@Validated
@RequestMapping(API_PATH)
@SuppressWarnings("ClassFanOutComplexity")
public class HafenWriteController {
    static final String PROBLEM_PATH = "/problem/";

    private static final String VERSIONSNUMMER_FEHLT = "Versionsnummer fehlt";
    private static final Logger LOGGER = LoggerFactory.getLogger(HafenWriteController.class);
    private static final int MIN_ETAG_LENGTH = 3;

    private final HafenWriteService service;
    private final HafenMapper mapper;


    HafenWriteController(final HafenWriteService service, final HafenMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Einen neuen Hafen anlegen", tags = "Neuanlegen")
    @ApiResponse(responseCode = "201", description = "Hafen angelegt")
    @ApiResponse(responseCode = "400", description = "Syntaktische Fehler im Request-Body")
    @ApiResponse(responseCode = "422", description = "Ungültige Werte oder UnLocode bereits vorhanden")
    ResponseEntity<Void> post(
        @RequestBody @Validated({Default.class, OnCreate.class}) final HafenDTO hafenDTO,
        final HttpServletRequest request
    ) {
        LOGGER.debug("post: {}", hafenDTO);

        final var hafenInput = mapper.toHafen(hafenDTO);
        final var optional = service.create(hafenInput);

        if (optional.isEmpty()) {
            return ResponseEntity.unprocessableEntity().build();
        }

        final var hafen = optional.orElseThrow();
        final var baseUri = request.getRequestURL();
        final var location = URI.create(baseUri.toString() + '/' + hafen.getUnLocode());
        return created(location).build();
    }

    @PutMapping(path = "{unLocode:" + UNLOCODE_PATTERN + "}", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Einen Hafen mit neuen Werten aktualisieren", tags = "Aktualisieren")
    @ApiResponse(responseCode = "204", description = "Aktualisiert")
    @ApiResponse(responseCode = "400", description = "Syntaktische Fehler im Request-Body")
    @ApiResponse(responseCode = "404", description = "Hafen nicht vorhanden")
    @ApiResponse(responseCode = "412", description = "Versionskonflikt")
    @ApiResponse(responseCode = "422", description = "Ungültige Werte")
    ResponseEntity<Void> put(
        @PathVariable final String unLocode,
        @RequestBody @Validated final HafenDTO hafenDTO,
        @RequestHeader("If-Match") final Optional<String> version,
        final HttpServletRequest request
    ) {
        LOGGER.debug("put: unLocode={}, {}", unLocode, hafenDTO);

        final int versionInt = getVersion(version, request);
        final var hafenInput = mapper.toHafen(hafenDTO);
        final var optional = service.update(unLocode, hafenInput, versionInt);

        if (optional.isEmpty()) {
            LOGGER.debug("put: Versionskonflikt oder ungueltiger UnLocode");
            return ResponseEntity.status(PRECONDITION_FAILED).build();
        }

        final var hafen = optional.orElseThrow();
        LOGGER.debug("put: {}", hafen);

        return noContent().eTag("\"" + hafen.getVersion() + '"').build();
    }


    private int getVersion(final Optional<String> versionOpt, final HttpServletRequest request) {
        LOGGER.trace("getVersion: {}", versionOpt);
        final var versionStr = versionOpt.orElseThrow(() -> new VersionInvalidException(
            PRECONDITION_REQUIRED,
            VERSIONSNUMMER_FEHLT,
            URI.create(request.getRequestURL().toString()))
        );
        if (versionStr.length() < MIN_ETAG_LENGTH ||
            versionStr.charAt(0) != '"' ||
            versionStr.charAt(versionStr.length() - 1) != '"') {
            throw new VersionInvalidException(
                PRECONDITION_FAILED,
                "Ungueltiges ETag " + versionStr,
                URI.create(request.getRequestURL().toString())
            );
        }

        final int version;
        try {
            version = Integer.parseInt(versionStr.substring(1, versionStr.length() - 1));
        } catch (final NumberFormatException ex) {
            throw new VersionInvalidException(
                PRECONDITION_FAILED,
                "Ungueltiges ETag " + versionStr,
                URI.create(request.getRequestURL().toString()),
                ex
            );
        }

        LOGGER.trace("getVersion: version={}", version);
        return version;
    }

    @ExceptionHandler
    ProblemDetail onConstraintViolations(
        final MethodArgumentNotValidException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onConstraintViolations: {}", ex.getMessage());

        final var detailMessages = ex.getDetailMessageArguments();
        final var detail = detailMessages == null
            ? "Constraint Violations"
            : ((String) detailMessages[1]).replace(", and ", ", ");
        final var problemDetail = ProblemDetail.forStatusAndDetail(UNPROCESSABLE_ENTITY, detail);
        problemDetail.setType(URI.create(PROBLEM_PATH + ProblemType.CONSTRAINTS.getValue()));
        problemDetail.setInstance(URI.create(request.getRequestURL().toString()));

        return problemDetail;
    }

    @ExceptionHandler(produces = APPLICATION_JSON_VALUE)
    ProblemDetail onVersionOutdated(
        final VersionOutdatedException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onVersionOutdated: {}", ex.getMessage());
        final var problemDetail = ProblemDetail.forStatusAndDetail(PRECONDITION_FAILED, ex.getMessage());
        problemDetail.setType(URI.create(PROBLEM_PATH + ProblemType.PRECONDITION.getValue()));
        problemDetail.setInstance(URI.create(request.getRequestURL().toString()));
        return problemDetail;
    }

    @ExceptionHandler
    ProblemDetail onMessageNotReadable(
        final HttpMessageNotReadableException ex,
        final HttpServletRequest request
    ) {
        LOGGER.debug("onMessageNotReadable: {}", ex.getMessage());
        final var problemDetail = ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.getMessage());
        problemDetail.setType(URI.create(PROBLEM_PATH + ProblemType.BAD_REQUEST.getValue()));
        problemDetail.setInstance(URI.create(request.getRequestURL().toString()));
        return problemDetail;
    }
    @DeleteMapping(path = "{unLocode:" + UNLOCODE_PATTERN + "}")
    @Operation(summary = "Einen Hafen löschen", tags = "Löschen")
    @ApiResponse(responseCode = "204", description = "Hafen gelöscht")
    @ApiResponse(responseCode = "404", description = "Hafen nicht gefunden")
    @ResponseStatus(NO_CONTENT)
    void delete(@PathVariable final String unLocode) {
        service.deleteByUnLocode(unLocode);
    }

}
