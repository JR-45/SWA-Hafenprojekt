package com.acme.hafen.graphql;

import com.acme.hafen.entity.Hafen;
import com.acme.hafen.security.JwtService;
import com.acme.hafen.security.RolleAdmin;
import com.acme.hafen.security.RolleAdminOrUser;
import com.acme.hafen.service.HafenReadService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import static java.util.Collections.emptyMap;

@Controller
class HafenQueryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(HafenQueryController.class);

    private final HafenReadService service;
    private final JwtService jwtService;

    HafenQueryController(final HafenReadService service, final JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @QueryMapping("hafen")
    @RolleAdminOrUser
    Hafen findById(@Argument final UUID id, final Authentication authentication) {
        final var username = jwtService.getUsername(authentication);
        LOGGER.debug("findById: id={}, username={}", id, username);

        // Nur Logging – keine Übergabe nötig
        final var hafen = service.findById(id);

        LOGGER.debug("findById: hafen={}", hafen);
        return hafen;
    }

    @QueryMapping("haefen")
    @RolleAdmin
    Collection<Hafen> find(@Argument @Nullable final Suchkriterien input) {
        LOGGER.debug("find: input={}", input);
        final Map<String, List<String>> suchkriterien = input == null ? emptyMap() : input.toMap();
        final var pageRequest = PageRequest.of(0, 100);
        final var haefen = service.find(suchkriterien, pageRequest);
        LOGGER.debug("find: Hafen={}", haefen);
        return haefen.getContent();
    }
}
