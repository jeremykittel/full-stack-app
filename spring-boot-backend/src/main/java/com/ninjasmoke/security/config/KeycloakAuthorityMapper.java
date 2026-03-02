package com.ninjasmoke.security.config;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

final class KeycloakAuthorityMapper {

    private KeycloakAuthorityMapper() {}

    static Set<String> toPersistedAuthorities(Set<String> clientRoles) {
        Set<String> out = new HashSet<>();
        if (clientRoles == null || clientRoles.isEmpty()) return out;

        for (String r : clientRoles) {
            if (r == null) continue;
            String role = r.trim();
            if (role.isEmpty()) continue;

            // Always store raw value (permissions like admin:read)
            out.add(role);

            // Only add ROLE_ form for label roles (ADMIN/MANAGER/USER), not for permission strings with ':'
            if (!role.contains(":")) {
                out.add("ROLE_" + role);
            }
        }
        return out;
    }

    static Collection<? extends GrantedAuthority> toGrantedAuthorities(Set<String> clientRoles) {
        Set<GrantedAuthority> out = new HashSet<>();
        if (clientRoles == null || clientRoles.isEmpty()) return out;

        for (String r : clientRoles) {
            if (r == null) continue;
            String role = r.trim();
            if (role.isEmpty()) continue;

            out.add(new SimpleGrantedAuthority(role));
            if (!role.contains(":")) {
                out.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        return out;
    }
}