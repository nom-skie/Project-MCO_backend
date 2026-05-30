package com.ws101.E_Proseso.Project.MCO.config;

import com.ws101.E_Proseso.Project.MCO.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Utility component that generates, parses, and validates stateless JSON Web Tokens.
 * Abstracts all JWT concerns away from the authentication filter and controllers.
 */
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiry-ms}")
    private long jwtExpirationInMs;

    private Key signingKey;

    /**
     * Derives the HMAC-SHA signing key from the configured secret string.
     * Called automatically by Spring after dependency injection.
     */
    @PostConstruct
    protected void init() {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Issues a signed JWT upon successful authentication.
     * Embeds the user's ID, name, and role as custom claims.
     * The password is never included.
     *
     * @param authentication the successful Spring Security authentication object
     * @return a compact, URL-safe JWT string
     */
    public String generateToken(Authentication authentication) {
        User userPrincipal = (User) authentication.getPrincipal();
        Date now        = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(userPrincipal.getEmail())
                .claim("id",        userPrincipal.getId())
                .claim("firstName", userPrincipal.getFirstName())
                .claim("lastName",  userPrincipal.getLastName())
                .claim("role",      userPrincipal.getRole().name())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the user's email address from a valid JWT's subject claim.
     *
     * @param token a signed, non-expired JWT string
     * @return the email address embedded in the token subject
     */
    public String getEmailFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    /**
     * Validates a JWT against the signing key.
     * Returns {@code false} for expired, tampered, or malformed tokens
     * without throwing — invalid tokens simply fail silently so the
     * filter chain can proceed unauthenticated.
     *
     * @param authToken the JWT string to validate
     * @return {@code true} if the token is valid; {@code false} otherwise
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
