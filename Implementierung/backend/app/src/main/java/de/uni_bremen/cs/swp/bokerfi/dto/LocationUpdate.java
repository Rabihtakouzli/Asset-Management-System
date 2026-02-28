package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Aktualisieren eines Standorts.
 *
 * @param name        Der neue Name.
 * @param description Die neue Beschreibung.
 */
public record LocationUpdate(String name, String description, java.util.Set<String> sections) {
}
