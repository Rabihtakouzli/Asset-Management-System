package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * Repräsentiert eine Kategorie oder einen Typ von Assets (z.B. "Laptop",
 * "Monitore").
 */
@Entity
public class AssetType extends DBEntity {
    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String description;

    /**
     * Standard-Konstruktor.
     */
    public AssetType() {
    }

    /**
     * Konstruktor mit Name.
     *
     * @param name Der Name des Typs.
     */
    public AssetType(String name) {
        this.name = name;
    }

    /**
     * Gibt den Namen des Typs zurück.
     *
     * @return Der Name.
     */
    public String getName() {
        return name;
    }

    /**
     * Setzt den Namen des Typs.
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
}
