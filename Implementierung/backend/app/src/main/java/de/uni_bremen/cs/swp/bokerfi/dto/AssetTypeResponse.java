package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * Antwort-DTO für einen Asset-Typ.
 *
 * @param id          Die ID.
 * @param uuid        Die UUID.
 * @param name        Der Name.
 * @param description Die Beschreibung.
 */
public record AssetTypeResponse(
                Long id,
                Long uuid,
                String name,
                String description) {
}
