package com.example.lambfinancial.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
            new JwtGrantedAuthoritiesConverter();

    @Value("${jwt.auth.converter.principle-attribute:preferred_username}")
    private String principleAttribute;

    @Value("${jwt.auth.converter.resource-id:upeu-client-api-rest}")
    private String resourceId;

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        log.info("Converting JWT token to authentication token...");
        log.info("Resource ID configured: {}", resourceId);
        
        // Log all claims in the token
        log.info("JWT Token claims:");
        jwt.getClaims().forEach((key, value) -> {
            log.info("Claim '{}': {}", key, value);
        });
        
        // Only use client-specific roles, not the default scope-based authorities
        Collection<GrantedAuthority> resourceAuthorities = (Collection<GrantedAuthority>) extractResourceRoles(jwt);
        log.info("Client-specific authorities extracted: {}", resourceAuthorities);
        
        log.info("Final authorities list (client-only): {}", resourceAuthorities);
        
        return new JwtAuthenticationToken(
                jwt,
                resourceAuthorities,
                getPrincipleClaimName(jwt)
        );
    }


    private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
        log.info("Extracting resource roles from JWT token...");

        Map<String, Object> resourceAccess;
        Map<String, Object> resource;
        Collection<String> resourceRoles;

        // Check if resourceAccess claim exists
        if (jwt.getClaim("resource_access") == null) {
            log.info("No 'resource_access' claim found in token");
            return Set.of();
        }
        
        resourceAccess = jwt.getClaim("resource_access");
        log.info("Resource access claim contains clients: {}", resourceAccess.keySet());

        // Check if our resourceId exists in resourceAccess
        if (resourceAccess.get(resourceId) == null) {
            log.info("No client entry found for resourceId: '{}'", resourceId);
            
            // Try to check if upeu-client-api-rest exists as a fallback
            String fallbackClientId = "upeu-client-api-rest";
            if (!fallbackClientId.equals(resourceId) && resourceAccess.get(fallbackClientId) != null) {
                log.info("Found fallback client ID '{}' in resource_access", fallbackClientId);
                resource = (Map<String, Object>) resourceAccess.get(fallbackClientId);
            } else {
                // If no fallback, return empty set
                return Set.of();
            }
        } else {
            // Get the resource for our resourceId
            resource = (Map<String, Object>) resourceAccess.get(resourceId);
            log.info("Found client entry for resourceId '{}': {}", resourceId, resource);
        }

        // Extract roles from the resource
        if (resource.get("roles") == null) {
            log.info("No 'roles' entry found in the client resource");
            return Set.of();
        }
        
        resourceRoles = (Collection<String>) resource.get("roles");
        log.info("Found roles for client: {}", resourceRoles);
        
        // Convert roles to authorities
        Set<SimpleGrantedAuthority> authorities = resourceRoles
                .stream()
                .map(role -> {
                    String authorityName = "ROLE_" + role;
                    log.info("Adding authority: {}", authorityName);
                    return new SimpleGrantedAuthority(authorityName);
                })
                .collect(Collectors.toSet());
                
        log.info("Extracted {} authorities from resource roles", authorities.size());
        return authorities;
    }


    private String getPrincipleClaimName(Jwt jwt) {
        String claimName = JwtClaimNames.SUB;
        if (principleAttribute != null) {
            claimName = principleAttribute;
        }
        log.info("Using principal claim name: {}", claimName);
        String principalValue = jwt.getClaim(claimName);
        log.info("Principal claim value: {}", principalValue);
        return principalValue;
    }
}


