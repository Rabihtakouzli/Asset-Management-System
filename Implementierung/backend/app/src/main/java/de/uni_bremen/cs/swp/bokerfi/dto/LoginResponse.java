package de.uni_bremen.cs.swp.bokerfi.dto;

import de.uni_bremen.cs.swp.bokerfi.model.UserRole;
import java.util.List;

/**
 * Antwort-DTO beim erfolgreichen Login.
 *
 * @param id    Die Benutzer-ID.
 * @param email Die E-Mail.
 * @param role  Die Rolle.
 * @param roles Liste der Rollen.
 * @param token Das JWT-Token.
 */
public record LoginResponse(
        Long id,
        String email,
        UserRole role,
        List<UserRole> roles,
        String token) {

    /**
     * Gibt das Access-Token zurück (für JSON-Mapping).
     *
     * @return Das Token.
     */
    @com.fasterxml.jackson.annotation.JsonProperty("accessToken")
    public String getAccessToken() {
        return token;
    }

    /**
     * Gibt das Access-Token im Snake-Case-Format zurück.
     *
     * @return Das Token.
     */
    @com.fasterxml.jackson.annotation.JsonProperty("access_token")
    public String getAccessTokenSnake() {
        return token;
    }

    /**
     * Gibt das JWT zurück.
     *
     * @return Das JWT.
     */
    @com.fasterxml.jackson.annotation.JsonProperty("jwt")
    public String getJwt() {
        return token;
    }
}
