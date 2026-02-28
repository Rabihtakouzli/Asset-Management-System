package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * DTO zum Erstellen eines neuen Assets.
 *
 * @param inventoryNumber Die Inventarnummer (Pflichtfeld).
 * @param name            Der Name des Assets (Pflichtfeld).
 * @param assetTypeId     Die ID des Asset-Typs (Pflichtfeld).
 * @param locationId      Die ID des Standorts (optional).
 * @param purchaseDate    Das Kaufdatum.
 * @param warrantyEnd     Das Ende der Garantie.
 * @param condition       Der Zustand.
 */
public record AssetCreate(
                @jakarta.validation.constraints.NotBlank String inventoryNumber,
                @jakarta.validation.constraints.NotBlank String name,
                @jakarta.validation.constraints.NotNull @com.fasterxml.jackson.annotation.JsonAlias({
                                "typeId", "assetType", "type", "asset_type_id" }) Long assetTypeId,
                @com.fasterxml.jackson.annotation.JsonAlias({ "location", "location_id" }) Long locationId,
                java.time.LocalDate purchaseDate,
                java.time.LocalDate warrantyEnd,
                String condition,
                String model,
                String description,
                String section) {
}
