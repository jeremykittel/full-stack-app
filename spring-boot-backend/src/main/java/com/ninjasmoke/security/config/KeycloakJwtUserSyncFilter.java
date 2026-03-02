package com.ninjasmoke.security.config;

import com.ninjasmoke.security.user.KeycloakUserProvisioningService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class KeycloakJwtUserSyncFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(KeycloakJwtUserSyncFilter.class);

    private final KeycloakUserProvisioningService provisioningService;

    @Value("${security.oauth2.client-id}")
    private String clientId;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            var jwt = jwtAuth.getToken();

            Set<String> clientRoles = KeycloakRoleMappingSupport.readClientRoles(jwt.getClaims(), clientId);
            log.info("Client roles for clientId='{}' sub='{}': {}", clientId, jwt.getSubject(), clientRoles);

            var authoritiesToPersist = KeycloakAuthorityMapper.toPersistedAuthorities(clientRoles);
            provisioningService.upsertFromJwt(jwt, authoritiesToPersist);
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path == null || !path.startsWith("/api/");
    }
}