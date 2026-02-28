package de.uni_bremen.cs.swp.bokerfi.exception;

/**
 * Eigene Exception-Klasse für die Anwendung.
 * Enthält einen ErrorCode zur genaueren Bestimmung des Fehlers.
 */
public class BokerfiException extends RuntimeException {
    private final BokerfiErrorCode errorCode;

    /**
     * Konstruktor mit ErrorCode.
     *
     * @param errorCode Der Fehlercode.
     */
    public BokerfiException(BokerfiErrorCode errorCode) {
        super(errorCode.name());
        this.errorCode = errorCode;
    }

    /**
     * Gibt den ErrorCode zurück.
     *
     * @return Der ErrorCode.
     */
    public BokerfiErrorCode getErrorCode() {
        return errorCode;
    }
}
