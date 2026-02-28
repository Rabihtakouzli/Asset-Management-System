package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Erstellen eines Standorts.
 *
 * @param name        Der Name des Standorts.
 * @param description Die Beschreibung.
 */
public record LocationCreate(String name, String description, java.util.Set<String> sections) {
}
