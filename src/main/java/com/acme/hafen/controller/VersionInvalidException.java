package com.acme.hafen.controller;

import java.net.URI;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;
import static com.acme.hafen.controller.HafenWriteController.PROBLEM_PATH;
import static com.acme.hafen.controller.ProblemType.PRECONDITION;

class VersionInvalidException extends ErrorResponseException {

    private static final long serialVersionUID = 1L;

    VersionInvalidException(final HttpStatusCode status, final String message, final URI uri) {
        this(status, message, uri, new IllegalArgumentException("Invalid version"));
    }

    VersionInvalidException(
        final HttpStatusCode status,
        final String message,
        final URI uri,
        final Throwable cause
    ) {
        super(status, asProblemDetail(status, message, uri), cause);
    }

    private static ProblemDetail asProblemDetail(final HttpStatusCode status, final String detail, final URI uri) {
        final var problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setType(URI.create(PROBLEM_PATH + PRECONDITION.getValue()));
        problemDetail.setInstance(uri);
        return problemDetail;
    }
}
