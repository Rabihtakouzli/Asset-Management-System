package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.Asset;
import org.springframework.stereotype.Repository;

/**
 * Repository für den Zugriff auf Assets.
 */
@Repository
public interface AssetRepository extends BaseRepository<Asset> {
        /**
         * Prüft, ob ein Asset mit der gegebenen Inventarnummer existiert.
         *
         * @param inventoryNumber Die Inventarnummer.
         * @return true, wenn existiert.
         */
        boolean existsByInventoryNumber(String inventoryNumber);

        /**
         * Findet alle Assets, die aktuell einem Benutzer zugewiesen sind.
         *
         * @param assigneeId Die ID des Benutzers.
         * @return Liste der Assets.
         */
        java.util.List<Asset> findByAssignee_Id(Long assigneeId);

        /**
         * Findet Assets gefiltert nach Standort und/oder zugewiesenem Benutzer.
         * Unterstützt Paginierung.
         *
         * @param locationId Optional: Standort-ID.
         * @param assigneeId Optional: Benutzer-ID.
         * @param pageable   Paginierungsinformationen.
         * @return Eine Seite von Assets.
         */
        @org.springframework.data.jpa.repository.Query("SELECT a FROM Asset a " +
                        "WHERE (:assigneeId IS NULL OR a.assignee.id = :assigneeId) " +
                        "AND (:locationId IS NULL OR a.location.id = :locationId)")
        org.springframework.data.domain.Page<Asset> findAllFiltered(
                        @org.springframework.data.repository.query.Param("locationId") Long locationId,
                        @org.springframework.data.repository.query.Param("assigneeId") Long assigneeId,
                        org.springframework.data.domain.Pageable pageable);

        long countByType_Id(Long typeId);

        long countByLocation_Id(Long locationId);
}
