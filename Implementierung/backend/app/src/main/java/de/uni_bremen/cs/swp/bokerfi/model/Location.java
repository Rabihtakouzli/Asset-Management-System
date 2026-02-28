package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;

/**
 * Repräsentiert einen Standort, an dem sich Assets befinden können.
 */
@Entity
public class Location extends DBEntity {

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @jakarta.persistence.ElementCollection(fetch = jakarta.persistence.FetchType.EAGER)
    @jakarta.persistence.CollectionTable(name = "location_sections", joinColumns = @jakarta.persistence.JoinColumn(name = "location_id"))
    @Column(name = "section_name")
    private java.util.Set<String> sections = new java.util.HashSet<>();

    /**
     * Standard-Konstruktor.
     */
    public Location() {
    }

    /**
     * Konstruktor mit Name und Beschreibung.
     *
     * @param name        Der Name des Standorts.
     * @param description Die Beschreibung.
     */
    public Location(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Gibt den Namen des Standorts zurück.
     *
     * @return Der Name.
     */
    public String getName() {
        return name;
    }

    /**
     * Setzt den Namen des Standorts.
     *
     * @param name Der neue Name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gibt die Beschreibung zurück.
     *
     * @return Die Beschreibung.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Setzt die Beschreibung.
     *
     * @param description Die neue Beschreibung.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    public java.util.Set<String> getSections() {
        return sections;
    }

    public void setSections(java.util.Set<String> sections) {
        this.sections = sections;
    }
}
