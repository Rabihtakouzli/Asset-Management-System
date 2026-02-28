package de.uni_bremen.cs.swp.bokerfi.dto;

import de.uni_bremen.cs.swp.bokerfi.model.UserRole;

/**
 * DTO zum Erstellen eines Benutzers.
 *
 * @param firstName       Der Vorname.
 * @param lastName        Der Nachname.
 * @param email           Die E-Mail-Adresse.
 * @param password        Das Passwort.
 * @param personnelNumber Die Personalnummer.
 * @param role            Die Rolle.
 */
public record UserCreate(
        String firstName,
        String lastName,
        String email,
        String password,
        @com.fasterxml.jackson.annotation.JsonProperty("personnelNumber") @com.fasterxml.jackson.annotation.JsonAlias({
                "personnelNumber", "employeeNumber" }) String personnelNumber,
        UserRole role,
        java.time.LocalDate birthDate) {
}
