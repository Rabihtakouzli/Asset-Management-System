package de.uni_bremen.cs.swp.bokerfi.dto;

/**
 * Standard-Antwort bei Fehlern.
 *
 * @param status    HTTP-Statuscode.
 * @param message   Fehlermeldung.
 * @param errorCode Anwendungs-Fehlercode.
 */
public record ErrorResponse(
                int status,
                String message,
                String errorCode) {
}
