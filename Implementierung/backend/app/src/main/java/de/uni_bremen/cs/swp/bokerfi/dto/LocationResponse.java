package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * Antwort-DTO für einen Standort.
 *
 * @param id          Die ID.
 * @param uuid        Die UUID.
 * @param name        Der Name.
 * @param description Die Beschreibung.
 */
public record LocationResponse(
                Long id,
                Long uuid,
                String name,
                String description,
                java.util.Set<String> sections) {
}
