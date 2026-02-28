package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.ManyToOne;

/**
 * Repräsentiert einen Vermögensgegenstand (Asset) im System.
 * Enthält Informationen wie Inventarnummer, Name, Typ, Standort und Zuweisung.
 */
@Entity
public class Asset extends DBEntity {

    @Column(nullable = false, unique = true)
    private String inventoryNumber;

    @Column(nullable = false)
    private String name;

    @Column
    private String model;

    @Column(length = 2000)
    private String description;

    @Column
    private String section;

    @ManyToOne(optional = false)
    private AssetType type;

    @ManyToOne
    private Location location;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @jakarta.persistence.JoinColumn(name = "assignee_id", nullable = true)
    private User assignee;

    @Column
    private java.time.LocalDate purchaseDate;

    @Column
    private java.time.LocalDate warrantyEnd;

    @Column(name = "asset_condition")
    private String condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AssetStatus status = AssetStatus.IN_STOCK;

    /**
     * Standard-Konstruktor.
     */
    public Asset() {
    }

    /**
     * Gibt die Inventarnummer zurück.
     *
     * @return Die Inventarnummer.
     */
    public String getInventoryNumber() {
        return inventoryNumber;
    }

    /**
     * Setzt die Inventarnummer.
     *
     * @param inventoryNumber Die neue Inventarnummer.
     */
    public void setInventoryNumber(String inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }

    /**
     * Gibt den Namen des Assets zurück.
     *
     * @return Der Name.
     */
    public String getName() {
        return name;
    }

    /**
     * Setzt den Namen des Assets.
     *
     * @param name Der neue Name.
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    /**
     * Gibt den Typ des Assets zurück.
     *
     * @return Der Asset-Typ.
     */
    public AssetType getType() {
        return type;
    }

    /**
     * Setzt den Typ des Assets.
     *
     * @param type Der neue Asset-Typ.
     */
    public void setType(AssetType type) {
        this.type = type;
    }

    /**
     * Gibt den Standort des Assets zurück.
     *
     * @return Der Standort.
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Setzt den Standort des Assets.
     *
     * @param location Der neue Standort.
     */
    public void setLocation(Location location) {
        this.location = location;
    }

    /**
     * Gibt den zugewiesenen Benutzer zurück.
     *
     * @return Der Benutzer oder null, wenn nicht zugewiesen.
     */
    public User getAssignee() {
        return assignee;
    }

    /**
     * Setzt den zugewiesenen Benutzer.
     *
     * @param assignee Der Benutzer.
     */
    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    // Helpers for sorting
    /**
     * Hilfsmethode: Gibt die ID des Standorts zurück.
     *
     * @return Die Standort-ID oder null.
     */
    public Long getLocationId() {
        return location != null ? location.getId() : null;
    }

    /**
     * Hilfsmethode: Gibt die ID des Asset-Typs zurück.
     *
     * @return Die Typ-ID oder null.
     */
    public Long getTypeId() {
        return type != null ? type.getId() : null;
    }

    /**
     * Gibt das Kaufdatum zurück.
     *
     * @return Das Kaufdatum.
     */
    public java.time.LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    /**
     * Setzt das Kaufdatum.
     *
     * @param purchaseDate Das neue Kaufdatum.
     */
    public void setPurchaseDate(java.time.LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    /**
     * Gibt das Ende der Garantie zurück.
     *
     * @return Das Garantieende.
     */
    public java.time.LocalDate getWarrantyEnd() {
        return warrantyEnd;
    }

    /**
     * Setzt das Ende der Garantie.
     *
     * @param warrantyEnd Das neue Garantieende.
     */
    public void setWarrantyEnd(java.time.LocalDate warrantyEnd) {
        this.warrantyEnd = warrantyEnd;
    }

    /**
     * Gibt den Zustand des Assets zurück (Text).
     *
     * @return Der Zustand.
     */
    public String getCondition() {
        return condition;
    }

    /**
     * Setzt den Text für den Zustand des Assets.
     *
     * @param condition Der Zustand.
     */
    public void setCondition(String condition) {
        this.condition = condition;
    }

    /**
     * Gibt den aktuellen Status des Assets zurück.
     *
     * @return Der Status (Enum).
     */
    public AssetStatus getStatus() {
        return status;
    }

    /**
     * Setzt den Status des Assets.
     *
     * @param status Der neue Status.
     */
    public void setStatus(AssetStatus status) {
        this.status = status;
    }

}
