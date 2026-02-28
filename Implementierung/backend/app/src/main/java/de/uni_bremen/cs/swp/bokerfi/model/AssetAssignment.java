package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Repräsentiert die Zuweisung eines Assets zu einem Benutzer.
 * Speichert Zeiträume und Status der Zuweisung.
 */
@Entity
@Getter
@Setter
public class AssetAssignment extends DBEntity {

    /** Das zugewiesene Asset. */
    @ManyToOne
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    /** Der Benutzer, dem das Asset zugewiesen ist. */
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Wann die Zuweisung beginnen soll. */
    private LocalDateTime startsAt;
    /** Wann die Zuweisung enden soll (Rückgabefrist). */
    private LocalDateTime returnDeadline;
    /** Wann das Asset tatsächlich übergeben wurde. */
    private LocalDateTime handedOverAt;
    /** Wann das Asset zurückgegeben wurde. */
    private LocalDateTime returnedAt;

    /** Ob die Zuweisung aktuell aktiv ist. */
    private boolean active;
}
