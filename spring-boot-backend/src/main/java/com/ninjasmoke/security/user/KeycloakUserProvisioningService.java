package com.ninjasmoke.security.user;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KeycloakUserProvisioningService {

    private final UserRepository userRepository;

    @Transactional
    public void upsertFromOidcUser(OidcUser oidcUser, Set<String> keycloakAuthorities) {
        String keycloakId = oidcUser.getSubject();
        String email = trimToNull(oidcUser.getEmail());
        String firstName = trimToNull(oidcUser.getGivenName());
        String lastName = trimToNull(oidcUser.getFamilyName());

        upsertByKeycloakIdOnly(keycloakId, email, firstName, lastName, keycloakAuthorities);
    }

    @Transactional
    public void upsertFromJwt(Jwt jwt, Set<String> keycloakAuthorities) {
        String keycloakId = jwt.getSubject();
        String email = trimToNull(jwt.getClaimAsString("email"));
        String firstName = trimToNull(jwt.getClaimAsString("given_name"));
        String lastName = trimToNull(jwt.getClaimAsString("family_name"));

        upsertByKeycloakIdOnly(keycloakId, email, firstName, lastName, keycloakAuthorities);
    }

    private void upsertByKeycloakIdOnly(
            String keycloakId,
            String email,
            String firstName,
            String lastName,
            Set<String> keycloakAuthorities
    ) {
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new IllegalArgumentException("Cannot upsert user: keycloakId (sub) is null/blank");
        }

        Optional<User> existing = userRepository.findByKeycloakId(keycloakId);

        User user =
                existing.orElseGet(
                        () -> User.builder()
                                .keycloakId(keycloakId)
                                .build());

        user.setKeycloakId(keycloakId);

        if (email != null) user.setEmail(email.toLowerCase(Locale.ROOT));
        if (firstName != null) user.setFirstname(firstName);
        if (lastName != null) user.setLastname(lastName);

        user.setPassword(null);

        user.setAuthorities(new LinkedHashSet<>(keycloakAuthorities));
        user.setRole(deriveRoleFromAuthorities(keycloakAuthorities));

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new UserProvisioningConflictException(
                    "Failed to upsert Keycloak user for sub='" + keycloakId + "'. " +
                            "Likely cause: unique constraint violation (e.g., email already belongs to a different local user).",
                    e
            );
        }
    }

    private static Role deriveRoleFromAuthorities(Set<String> authorities) {
        if (authorities == null || authorities.isEmpty()) return Role.BASIC;
        if (authorities.contains("ADMIN") || authorities.contains("ROLE_ADMIN")) return Role.ADMIN;
        if (authorities.contains("MANAGER") || authorities.contains("ROLE_MANAGER")) return Role.MANAGER;
        return Role.USER;
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}