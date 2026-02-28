package de.uni_bremen.cs.swp.bokerfi.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.security.Key;
import java.util.Date;

/**
 * Hilfsklasse zum Erstellen und Validieren von JWT-Tokens.
 */
@Component
@Slf4j
public class TokenProvider {

    // Hardcoded secret removed. Now injected via @Value
    private static final long JWT_EXPIRATION_MS = 86400000; // 24 hours

    private final Key key;

    public TokenProvider(@Value("${bokerfi.security.jwt-secret}") String jwtSecret) {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Erstellt ein Token für eine authentifizierte Benutzersitzung.
     *
     * @param authentication Die Authentifizierung.
     * @return Das JWT-Token.
     */
    public String createToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername()) // email
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Erstellt ein Token direkt aus UserDetails.
     *
     * @param userDetails Die Benutzerdetails.
     * @return Das JWT-Token.
     */
    public String createToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Erstellt ein Token aus einem User-Objekt.
     *
     * @param user Der Benutzer.
     * @return Das JWT-Token.
     */
    public String createToken(de.uni_bremen.cs.swp.bokerfi.model.User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Extrahiert den Benutzernamen (E-Mail) aus einem Token.
     *
     * @param token Das JWT-Token.
     * @return Die E-Mail-Adresse.
     */
    public String getUserUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    /**
     * Validiert ein JWT-Token.
     * Prüft Signatur und Ablaufdatum.
     *
     * @param authToken Das zu prüfende Token.
     * @return true, wenn gültig, sonst false.
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken);
            return true;
        } catch (SecurityException | MalformedJwtException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}
