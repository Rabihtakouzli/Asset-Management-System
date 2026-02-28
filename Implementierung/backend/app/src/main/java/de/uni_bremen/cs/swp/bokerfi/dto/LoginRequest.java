package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO für den Login-Request.
 *
 * @param email    Die E-Mail.
 * @param password Das Passwort.
 */
public record LoginRequest(String email, String password) {
}
