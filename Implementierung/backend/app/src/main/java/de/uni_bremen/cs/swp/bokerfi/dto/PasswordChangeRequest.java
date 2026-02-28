package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO für das Ändern des Passworts.
 *
 * @param newPassword Das neue Passwort.
 */
public record PasswordChangeRequest(String newPassword) {
}
