package de.uni_bremen.cs.swp.bokerfi.model;

/**
 * Definiert die möglichen Status eines Assets im System.
 */
public enum AssetStatus {
    /** Im Lager verfügbar. */
    IN_STOCK,
    /** Bereit zur Abholung für Erst-Zuweisung. */
    READY_FOR_INITIAL_PICKUP,
    /** Einem Benutzer zugewiesen. */
    ASSIGNED,
    /** Als verloren markiert (noch nicht bestätigt). */
    MARKED_LOST,
    /** Als verloren bestätigt. */
    LOST,
    /** Wartet auf Rückgabe zur Reparatur. */
    WAITING_FOR_REPAIR_RETURN,
    /** Zurückgegeben für Reparatur. */
    RETURNED_REPAIR,
    /** In Wartung/Reparatur. */
    MAINTENANCE_REPAIR,
    /** Repariert und bereit zur Abholung. */
    READY_FOR_REPAIR_PICKUP,
    /** Wartet auf endgültige Rückgabe. */
    WAITING_FOR_FINAL_RETURN,
    /** Endgültig zurückgegeben. */
    RETURNED_FINAL,
    /** Endgültige Wartung/Prüfung. */
    MAINTENANCE_FINAL,
    /** Ausgemustert. */
    RETIRED
}
