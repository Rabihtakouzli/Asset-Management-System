package de.uni_bremen.cs.swp.bokerfi.dto;

import java.util.Map;

/**
 * Antwort-DTO für den Health-Check.
 *
 * @param status  Der Status (z.B. "UP").
 * @param details Weitere Details.
 */
public record HealthStatusResponse(String status, Map<String, String> details) {
}
