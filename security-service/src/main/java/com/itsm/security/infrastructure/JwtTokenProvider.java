package com.itsm.security.infrastructure;

import com.itsm.security.domain.model.SecurityContext;
import com.itsm.security.domain.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates and validates JWT tokens with tenant-aware claims.
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey signingKey;
    private final long accessTokenExpiry;
    private final long refreshTokenExpiry;
    private final String issuer;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                             @Value("${jwt.access-token-expiry}") long accessTokenExpiry,
                             @Value("${jwt.refresh-token-expiry}") long refreshTokenExpiry,
                             @Value("${jwt.issuer}") String issuer) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(
                Base64.getEncoder().encodeToString(secret.getBytes())));
        this.accessTokenExpiry = accessTokenExpiry;
        this.refreshTokenExpiry = refreshTokenExpiry;
        this.issuer = issuer;
    }

    /**
     * Generates an access token for the authenticated user.
     */
    public String generateAccessToken(User user, Set<String> accessibleTenants) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getUsername())
                .issuer(issuer)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenExpiry))
                .id(UUID.randomUUID().toString())
                .claim("tenant_id", user.getTenantId())
                .claim("tenants", new ArrayList<>(accessibleTenants))
                .claim("roles", user.getRoles().stream()
                        .map(r -> r.getName()).collect(Collectors.toSet()))
                .claim("groups", user.getGroups().stream()
                        .map(g -> g.getName()).collect(Collectors.toSet()))
                .claim("permissions", user.getRoles().stream()
                        .flatMap(r -> r.getPermissions().stream())
                        .map(p -> p.getName())
                        .collect(Collectors.toSet()))
                .claim("is_platform_admin", user.isPlatformAdmin())
                .claim("locale", user.getLocale() != null ? user.getLocale() : "en")
                .signWith(signingKey)
                .compact();
    }

    /**
     * Generates a long-lived refresh token.
     */
    public String generateRefreshToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getUsername())
                .issuer(issuer)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + refreshTokenExpiry))
                .id(UUID.randomUUID().toString())
                .claim("tenant_id", user.getTenantId())
                .claim("type", "refresh")
                .signWith(signingKey)
                .compact();
    }

    /**
     * Parses and validates a JWT, returning the claims.
     */
    public Claims validateToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts a SecurityContext from JWT claims.
     */
    public SecurityContext fromClaims(Claims claims) {
        @SuppressWarnings("unchecked")
        List<String> tenantList = claims.get("tenants", List.class);
        @SuppressWarnings("unchecked")
        List<String> roleList = claims.get("roles", List.class);
        @SuppressWarnings("unchecked")
        List<String> groupList = claims.get("groups", List.class);
        @SuppressWarnings("unchecked")
        List<String> permList = claims.get("permissions", List.class);

        return new SecurityContext(
                claims.getId(),
                claims.getSubject(),
                claims.get("tenant_id", String.class),
                tenantList != null ? new HashSet<>(tenantList) : Set.of(),
                roleList != null ? new HashSet<>(roleList) : Set.of(),
                groupList != null ? new HashSet<>(groupList) : Set.of(),
                permList != null ? new HashSet<>(permList) : Set.of(),
                Boolean.TRUE.equals(claims.get("is_platform_admin", Boolean.class)),
                claims.get("locale", String.class)
        );
    }
}
