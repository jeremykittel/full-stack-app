package com.ninjasmoke.security.config;

import com.ninjasmoke.security.user.KeycloakUserProvisioningService;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;

@Service
public class KeycloakOidcUserService extends OidcUserService {

  private final String clientId;
  private final JwtDecoder jwtDecoder;
  private final KeycloakUserProvisioningService provisioningService;

  public KeycloakOidcUserService(
          JwtDecoder jwtDecoder,
          KeycloakUserProvisioningService provisioningService,
          @Value("${security.oauth2.client-id}") String clientId) {
    this.jwtDecoder = jwtDecoder;
    this.provisioningService = provisioningService;
    this.clientId = clientId;
  }

  @Override
  public OidcUser loadUser(OidcUserRequest userRequest) {
    OidcUser delegate = super.loadUser(userRequest);

    Set<String> keycloakRoles =
            new HashSet<>(
                    KeycloakRoleMappingSupport.readClientRoles(delegate.getIdToken().getClaims(), clientId));

    OidcUserInfo userInfo = delegate.getUserInfo();
    if (userInfo != null) {
      keycloakRoles.addAll(KeycloakRoleMappingSupport.readClientRoles(userInfo.getClaims(), clientId));
    }

    String tokenValue = userRequest.getAccessToken().getTokenValue();
    Jwt accessTokenJwt = jwtDecoder.decode(tokenValue);
    keycloakRoles.addAll(KeycloakRoleMappingSupport.readClientRoles(accessTokenJwt.getClaims(), clientId));

    var authoritiesToPersist = KeycloakAuthorityMapper.toPersistedAuthorities(keycloakRoles);
    provisioningService.upsertFromOidcUser(delegate, authoritiesToPersist);

    Set<GrantedAuthority> mapped = new HashSet<>(delegate.getAuthorities());
    mapped.addAll(KeycloakAuthorityMapper.toGrantedAuthorities(keycloakRoles));

    String nameAttr = "preferred_username";
    Map<String, Object> idClaims = delegate.getIdToken().getClaims();
    if (!idClaims.containsKey(nameAttr)) {
      nameAttr = "sub";
    }

    return new DefaultOidcUser(mapped, delegate.getIdToken(), delegate.getUserInfo(), nameAttr);
  }
}