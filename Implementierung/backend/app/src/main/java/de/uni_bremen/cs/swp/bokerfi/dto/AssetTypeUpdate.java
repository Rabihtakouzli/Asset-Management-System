package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Aktualisieren eines Asset-Typs.
 *
 * @param name        Der neue Name.
 * @param description Die neue Beschreibung.
 */
public record AssetTypeUpdate(
        String name,
        String description) {
}
