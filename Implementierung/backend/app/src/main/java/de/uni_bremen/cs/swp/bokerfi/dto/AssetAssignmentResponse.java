package de.uni_bremen.cs.swp.bokerfi.dto;

import java.time.LocalDateTime;

/**
 * Antwort-DTO für eine Asset-Zuweisung.
 *
 * @param id           Die ID der Zuweisung.
 * @param assetId      Die ID des Assets.
 * @param userId       Die ID des Benutzers.
 * @param dateFrom     Startdatum.
 * @param dateTo       Geplantes Enddatum.
 * @param returnedDate Tatsächliches Rückgabedatum.
 */
public record AssetAssignmentResponse(
                Long id,
                Long assetId,
                Long userId,
                LocalDateTime dateFrom,
                LocalDateTime dateTo,
                LocalDateTime returnedDate) {
}
