package de.uni_bremen.cs.swp.bokerfi.dto;

import java.time.LocalDateTime;

public record AssignmentHistoryResponse(
        Long id,
        String userName,
        LocalDateTime startsAt,
        LocalDateTime returnDeadline,
        LocalDateTime returnedAt,
        boolean active) {
}
