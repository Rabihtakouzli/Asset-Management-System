package de.uni_bremen.cs.swp.bokerfi.dto;

import de.uni_bremen.cs.swp.bokerfi.model.UserRole;

/**
 * DTO zum Aktualisieren eines Benutzers.
 *
 * @param firstName       Der neue Vorname.
 * @param lastName        Der neue Nachname.
 * @param email           Die neue E-Mail.
 * @param personnelNumber Die neue Personalnummer.
 * @param role            Die neue Rolle.
 * @param active          Der neue Aktiv-Status.
 */
public record UserUpdate(
                @com.fasterxml.jackson.annotation.JsonAlias("first_name") String firstName,
                @com.fasterxml.jackson.annotation.JsonAlias("last_name") String lastName,
                String email,
                @com.fasterxml.jackson.annotation.JsonProperty("personnelNumber") @com.fasterxml.jackson.annotation.JsonAlias({
                                "personnel_number", "employeeNumber" }) String personnelNumber,
                UserRole role,
                Boolean active,
                java.time.LocalDate birthDate) {
}
