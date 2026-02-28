package de.uni_bremen.cs.swp.bokerfi.dto;

import java.time.LocalDateTime;

/**
 * DTO für das Erstellen einer neuen Asset-Zuweisung.
 *
 * @param userId   Die ID des Benutzers (optional, alternativ UUID).
 * @param userUuid Die UUID des Benutzers (optional, alternativ ID).
 * @param endsAt   Das geplante Ende der Zuweisung.
 */
public record AssetAssignmentCreate(
        @com.fasterxml.jackson.annotation.JsonAlias({
                "user_id", "userId", "assignee_id", "assigneeId", "person_id",
                "assignee" }) Long userId,
        @com.fasterxml.jackson.annotation.JsonAlias({ "user_uuid", "userUuid", "person_uuid", "personUuid",
                "uuid" }) String userUuid,
        @com.fasterxml.jackson.annotation.JsonAlias({ "starts_at",
                "startsAt" }) LocalDateTime startsAt,
        @com.fasterxml.jackson.annotation.JsonAlias("ends_at") LocalDateTime endsAt) {
}
