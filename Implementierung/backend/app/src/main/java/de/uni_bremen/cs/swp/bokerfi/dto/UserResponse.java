package de.uni_bremen.cs.swp.bokerfi.dto;

import de.uni_bremen.cs.swp.bokerfi.model.UserRole;

/**
 * Antwort-DTO für einen Benutzer.
 *
 * @param id              Die ID.
 * @param uuid            Die UUID.
 * @param firstName       Der Vorname.
 * @param lastName        Der Nachname.
 * @param email           Die E-Mail.
 * @param personnelNumber Die Personalnummer.
 * @param role            Die Hauptrolle.
 * @param roles           Alle Rollen.
 * @param active          Ob der Benutzer aktiv ist.
 */
public record UserResponse(
                Long id,
                Long uuid,
                String firstName,
                String lastName,
                String email,
                String personnelNumber,
                UserRole role,
                java.util.List<UserRole> roles,
                boolean active,
                java.time.LocalDate birthDate) {
        @com.fasterxml.jackson.annotation.JsonProperty("employeeNumber")
        public String getEmployeeNumber() {
                return personnelNumber;
        }
}
