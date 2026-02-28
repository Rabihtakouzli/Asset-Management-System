package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.AssetAssignment;
import de.uni_bremen.cs.swp.bokerfi.model.Asset;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository für Asset-Zuweisungen.
 */
@Repository
public interface AssetAssignmentRepository extends BaseRepository<AssetAssignment> {
    /**
     * Findet die aktuell aktive Zuweisung für ein Asset.
     *
     * @param asset Das Asset.
     * @return Die aktive Zuweisung (falls vorhanden).
     */
    List<AssetAssignment> findByAssetAndActiveTrue(Asset asset);

    @org.springframework.data.jpa.repository.Query("SELECT a FROM AssetAssignment a JOIN FETCH a.asset ass LEFT JOIN FETCH ass.assignee WHERE a.user.id = :userId AND a.active = true")
    List<AssetAssignment> findActiveByUserId(
            @org.springframework.web.bind.annotation.PathVariable("userId") Long userId);

    /**
     * Findet alle Zuweisungen für ein Asset, sortiert nach Startdatum (neueste
     * zuerst).
     *
     * @param asset Das Asset.
     * @return Liste der Zuweisungen.
     */
    /**
     * Findet alle aktiven Zuweisungen, deren Rückgabefrist vor dem angegebenen
     * Zeitpunkt liegt.
     *
     * @param date Der Vergleichszeitpunkt (z.B. jetzt).
     * @return Liste der überfälligen Zuweisungen.
     */
    List<AssetAssignment> findByActiveTrueAndReturnDeadlineBefore(java.time.LocalDateTime date);

    List<AssetAssignment> findByAssetOrderByStartsAtDesc(Asset asset);
}
