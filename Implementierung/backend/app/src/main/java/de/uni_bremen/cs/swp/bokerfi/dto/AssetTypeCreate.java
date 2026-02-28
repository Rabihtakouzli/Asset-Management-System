package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Erstellen eines Asset-Typs.
 *
 * @param name        Der Name des Typs.
 * @param description Eine Beschreibung.
 */
public record AssetTypeCreate(
        String name,
        String description) {
}
