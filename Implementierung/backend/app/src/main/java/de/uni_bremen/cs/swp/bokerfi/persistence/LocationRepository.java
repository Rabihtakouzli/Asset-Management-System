package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.Location;

import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository für Standorte.
 */
@Repository
public interface LocationRepository extends BaseRepository<Location> {
    /**
     * Findet einen Standort anhand des Namens.
     *
     * @param name Der Name.
     * @return Optional mit dem Standort.
     */
    Optional<Location> findByName(String name);
}
