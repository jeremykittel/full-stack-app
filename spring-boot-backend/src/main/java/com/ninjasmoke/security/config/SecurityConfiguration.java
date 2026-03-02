package com.ninjasmoke.security.config;

import static com.ninjasmoke.security.user.Permission.ADMIN_CREATE;
import static com.ninjasmoke.security.user.Permission.ADMIN_DELETE;
import static com.ninjasmoke.security.user.Permission.ADMIN_READ;
import static com.ninjasmoke.security.user.Permission.ADMIN_UPDATE;
import static com.ninjasmoke.security.user.Permission.MANAGER_CREATE;
import static com.ninjasmoke.security.user.Permission.MANAGER_DELETE;
import static com.ninjasmoke.security.user.Permission.MANAGER_READ;
import static com.ninjasmoke.security.user.Permission.MANAGER_UPDATE;
import static com.ninjasmoke.security.user.Role.ADMIN;
import static com.ninjasmoke.security.user.Role.MANAGER;
import static com.ninjasmoke.security.user.Role.USER;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

  private static final String[] SWAGGER_WHITE_LIST = {
          "/v2/api-docs",
          "/v3/api-docs",
          "/v3/api-docs/**",
          "/swagger-resources",
          "/swagger-resources/**",
          "/configuration/ui",
          "/configuration/security",
          "/swagger-ui/**",
          "/webjars/**",
          "/swagger-ui.html"
  };

  private final JwtAuthenticationConverter jwtAuthenticationConverter;
  private final KeycloakOidcUserService keycloakOidcUserService;
  private final KeycloakJwtUserSyncFilter keycloakJwtUserSyncFilter;

  @Bean
  @Order(10)
  public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/api/**")
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(
                    req ->
                            req.requestMatchers(SWAGGER_WHITE_LIST)
                                    .permitAll()
                                    .requestMatchers(GET, "/api/v1/books/**")
                                    .permitAll()
                                    .requestMatchers(POST, "/api/v1/books/**")
                                    .hasAnyRole(USER.name(), ADMIN.name(), MANAGER.name())
                                    .requestMatchers("/api/v1/management/**")
                                    .hasAnyRole(USER.name(), ADMIN.name(), MANAGER.name())
                                    .requestMatchers(GET, "/api/v1/management/**")
                                    .hasAnyAuthority(ADMIN_READ.getPermission(), MANAGER_READ.getPermission())
                                    .requestMatchers(POST, "/api/v1/management/**")
                                    .hasAnyAuthority(ADMIN_CREATE.getPermission(), MANAGER_CREATE.getPermission())
                                    .requestMatchers(PUT, "/api/v1/management/**")
                                    .hasAnyAuthority(ADMIN_UPDATE.getPermission(), MANAGER_UPDATE.getPermission())
                                    .requestMatchers(DELETE, "/api/v1/management/**")
                                    .hasAnyAuthority(ADMIN_DELETE.getPermission(), MANAGER_DELETE.getPermission())
                                    .anyRequest()
                                    .hasAnyRole(USER.name(), ADMIN.name(), MANAGER.name()))
            .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
            .oauth2ResourceServer(
                    oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
            .addFilterAfter(keycloakJwtUserSyncFilter, BearerTokenAuthenticationFilter.class);

    return http.build();
  }

  @Bean
  @Order(20)
  public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(
                    req ->
                            req.requestMatchers(SWAGGER_WHITE_LIST)
                                    .permitAll()
                                    .requestMatchers("/error")
                                    .permitAll()
                                    .anyRequest()
                                    .authenticated())
            .sessionManagement(session -> session.sessionCreationPolicy(IF_REQUIRED))
            .oauth2Login(
                    oauth2 ->
                            oauth2.userInfoEndpoint(
                                    userInfo -> userInfo.oidcUserService(keycloakOidcUserService)));

    return http.build();
  }
}