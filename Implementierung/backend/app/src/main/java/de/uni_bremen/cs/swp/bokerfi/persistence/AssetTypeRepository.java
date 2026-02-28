package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.AssetType;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository für Asset-Typen.
 */
@Repository
public interface AssetTypeRepository extends BaseRepository<AssetType> {
    /**
     * Findet einen Asset-Typ anhand des Namens (Case-Insensitive).
     *
     * @param name Der Name.
     * @return Optional mit dem Typ.
     */
    Optional<AssetType> findByNameIgnoreCase(String name);

    /**
     * Prüft, ob ein Asset-Typ mit Namen und Beschreibung existiert.
     *
     * @param name        Der Name.
     * @param description Die Beschreibung.
     * @return true, wenn existiert.
     */
    boolean existsByNameAndDescription(String name, String description);
}
