/*
 * Copyright (C) 2022 - present Juergen Zimmermann, Hochschule Karlsruhe
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.acme.hafen.graphql;

import com.acme.hafen.service.NotFoundException;
import graphql.GraphQLError;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

/// Abbildung von Exceptions auf [GraphQLError].
///
/// @author [Jürgen Zimmermann](mailto:Juergen.Zimmermann@h-ka.de)
@ControllerAdvice
final class GraphqlExceptionHandler {
    /// Konstruktor mit `package private` für _Spring_.
    GraphqlExceptionHandler() {
    }

    /// [GraphQlExceptionHandler], falls bei einer _Query_ oder _Mutation_ ein Kunde nicht gefunden wird.
    ///
    /// @param ex Exception vom Typ `NotFoundException`.
    /// @return Transformiertes Fehlerobjekt vom Typ `GraphQLError`.
    @GraphQlExceptionHandler
    GraphQLError onNotFound(final NotFoundException ex) {
        final var id = ex.getId();
        final var message = id == null
            ? "Kein Kunde gefunden: suchkriterien=" + ex.getSuchkriterien()
            : "Kein Kunde mit der ID " + id + " gefunden";
        return GraphQLError.newError()
            .errorType(NOT_FOUND)
            .message(message)
            .build();
    }
}
