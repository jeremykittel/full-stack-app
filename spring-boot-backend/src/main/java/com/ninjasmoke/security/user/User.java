package com.ninjasmoke.security.user;

import jakarta.persistence.*;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.*;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "_user",
        indexes = {
                @Index(name = "idx_user_keycloak_id", columnList = "keycloak_id", unique = true),
                @Index(name = "idx_user_email", columnList = "email", unique = true)
        })
public class User implements UserDetails {

  @Id @GeneratedValue private Integer id;

  @Column(name = "keycloak_id", unique = true)
  private String keycloakId;

  private String firstname;
  private String lastname;

  @Column(unique = true)
  private String email;

  /**
   * Will become unused once custom JWT is dropped.
   * Keep nullable for Keycloak-managed users.
   */
  private String password;

  @Enumerated(EnumType.STRING)
  private Role role;

  /**
   * Persisted authorities mirrored from Keycloak (e.g. ROLE_ADMIN, admin:read).
   * This is what we'll use for authorization in "option B".
   */
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "_user_authority", joinColumns = @JoinColumn(name = "user_id"))
  @Column(name = "authority", nullable = false)
  @Builder.Default
  private Set<String> authorities = new HashSet<>();

  @Override
  public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
    if (authorities != null && !authorities.isEmpty()) {
      return authorities.stream().map(SimpleGrantedAuthority::new).toList();
    }
    // Backward-compatible fallback for custom JWT mode during migration
    return role != null ? role.getAuthorities() : List.of();
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public @NonNull String getUsername() {
    return email != null ? email : "";
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }
}