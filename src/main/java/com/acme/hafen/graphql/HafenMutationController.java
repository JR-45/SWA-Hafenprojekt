/*
 * Copyright (C) 2025 - present Jeton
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

import com.acme.hafen.graphql.HafenInput.OnCreate;
import com.acme.hafen.service.HafenWriteService;
import graphql.GraphQLError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.groups.Default;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import static org.springframework.graphql.execution.ErrorType.BAD_REQUEST;

@Controller
@Validated
class HafenMutationController {
    private static final Logger LOGGER = LoggerFactory.getLogger(HafenMutationController.class);

    private final HafenWriteService service;
    private final HafenInputMapper mapper;

    HafenMutationController(final HafenWriteService service, final HafenInputMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @MutationMapping
    CreatePayload create(
        @Argument
        @Validated({Default.class, OnCreate.class})
        final HafenInput input
    ) {
        LOGGER.debug("create: input={}", input);
        final var hafenNew = mapper.toHafen(input);
        final var hafen = service.create(hafenNew)
            .orElseThrow(() -> new IllegalStateException("Hafen konnte nicht erstellt werden"));
        final var id = hafen.getUnLocode();
        LOGGER.debug("create: id={}", String.valueOf(id));
        return new CreatePayload(id);
    }

    @GraphQlExceptionHandler
    GraphQLError onDateTimeParseException(final DateTimeParseException ex) {
        final List<Object> path = List.of("input", "gruendung");
        return GraphQLError.newError()
            .errorType(BAD_REQUEST)
            .message("Das Datum " + ex.getParsedString() + " ist nicht korrekt.")
            .path(path)
            .build();
    }

    @GraphQlExceptionHandler
    Collection<GraphQLError> onConstraintViolations(final ConstraintViolationException ex) {
        return ex.getConstraintViolations()
            .stream()
            .map(this::violationToGraphQLError)
            .toList();
    }

    private GraphQLError violationToGraphQLError(final ConstraintViolation<?> violation) {
        final List<Object> path = new ArrayList<>(List.of("input"));

        final var propertyPath = violation.getPropertyPath();
        StreamSupport.stream(propertyPath.spliterator(), false)
            .filter(node -> !node.getName().equals("create") && !node.getName().equals("hafen"))
            .forEach(node -> path.add(node.toString()));

        return GraphQLError.newError()
            .errorType(BAD_REQUEST)
            .message(violation.getMessage())
            .path(path)
            .build();
    }
}
