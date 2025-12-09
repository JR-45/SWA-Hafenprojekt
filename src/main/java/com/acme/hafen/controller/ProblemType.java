package com.acme.hafen.controller;

/// Enum für ProblemDetail.type im Kontext von Fehlern bei REST-Requests.
/// Wird z. B. im HafenWriteController verwendet.
///
/// @author JRama
enum ProblemType {
    /// Constraints als Fehlerursache.
    CONSTRAINTS("constraints"),

    /// Fehler, wenn z. B. ein UnLocode bereits existiert.
    UNPROCESSABLE("unprocessable"),

    /// Fehler beim Header `If-Match`.
    PRECONDITION("precondition"),

    /// Fehler bei z. B. einer PUT- oder POST-Operation.
    BAD_REQUEST("badRequest");

    private final String value;

    ProblemType(final String value) {
        this.value = value;
    }

    /// Den internen Wert eines Enums ermitteln.
    ///
    /// @return Der interne Wert
    String getValue() {
        return value;
    }
}
