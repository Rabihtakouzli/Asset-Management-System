package de.uni_bremen.cs.swp.bokerfi.exception;

/**
 * Fehlercodes für die Anwendung.
 */
public enum BokerfiErrorCode {
    /** E-Mail existiert bereits. */
    EMAIL_ALREADY_EXISTS,

    /** Entity existiert nicht. */
    ENTITY_DOES_NOT_EXIST,

    // Zeitbereich ist ungültig (z. B. Start nach Ende)
    INVALID_TIME_RANGE,

    // Reservierung überschneidet sich mit einer bestehenden
    RESERVATION_TIME_CONFLICT,

    // Versionskonflikt bei Optimistic Locking
    VERSION_CONFLICT,

    // Entität existiert bereits
    ENTITY_ALREADY_EXISTS,

    // Ungültiger Zustandsübergang
    ILLEGAL_TRANSITION,

    // Bad Request (Allgemeine fehlerhafte Anfrage)
    BAD_REQUEST,

    // Conflict (Allgemeiner Konflikt)
    CONFLICT,

    // Benutzer ist deaktiviert
    USER_DEACTIVATED

}
