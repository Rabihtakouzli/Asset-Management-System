package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Aktualisieren eines Assets.
 *
 * @param inventoryNumber Die neue Inventarnummer.
 * @param name            Der neue Name.
 * @param assetTypeId     Die neue Typ-ID.
 * @param locationId      Die neue Standort-ID.
 * @param purchaseDate    Das neue Kaufdatum.
 * @param warrantyEnd     Das neue Garantieende.
 * @param condition       Der neue Zustand.
 */
public record AssetUpdate(
                String inventoryNumber,
                String name,
                @com.fasterxml.jackson.annotation.JsonAlias({
                                "typeId", "assetType", "type", "asset_type_id" }) Long assetTypeId,
                @com.fasterxml.jackson.annotation.JsonAlias({ "location", "location_id" }) Long locationId,
                java.time.LocalDate purchaseDate,
                java.time.LocalDate warrantyEnd,
                String condition,
                String model,
                String description,
                String section,
                de.uni_bremen.cs.swp.bokerfi.model.AssetStatus status) {
}
