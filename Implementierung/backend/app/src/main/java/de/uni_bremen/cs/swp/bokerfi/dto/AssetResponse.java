package de.uni_bremen.cs.swp.bokerfi.dto;

import de.uni_bremen.cs.swp.bokerfi.model.AssetStatus;

/**
 * Antwort-DTO für ein Asset.
 * Enthält Details zum Asset, Typ und Standort.
 *
 * @param id              Die Datenbank-ID.
 * @param uuid            Die fachliche UUID.
 * @param inventoryNumber Die Inventarnummer.
 * @param name            Der Name.
 * @param type            Der Asset-Typ.
 * @param location        Der Standort.
 * @param purchaseDate    Das Kaufdatum.
 * @param warrantyEnd     Das Garantieende.
 * @param condition       Der Zustand.
 * @param status          Der aktuelle Status.
 */
public record AssetResponse(
                Long id,
                Long uuid,
                String inventoryNumber,
                String name,
                AssetTypeResponse type,
                LocationResponse location,
                java.time.LocalDate purchaseDate,
                java.time.LocalDate warrantyEnd,
                String condition,
                String model,
                String description,
                String section,
                AssetStatus status,
                UserResponse assignee,
                java.time.LocalDate returnDeadline) {
}
