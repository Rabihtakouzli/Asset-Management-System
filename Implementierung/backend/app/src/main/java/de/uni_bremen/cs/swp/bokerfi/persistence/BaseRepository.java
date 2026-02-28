package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.DBEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;

/**
 * Generisches Basis-Repository für alle Entities.
 * Stellt gemeinsame Datenbank-Operationen bereit, wie z.B. Zugriff über UUID.
 *
 * @param <E> Der Typ der Entity.
 */
@NoRepositoryBean
public interface BaseRepository<E extends DBEntity>
        extends JpaRepository<E, Long> {

    /**
     * Sucht eine Entity anhand ihrer fachlichen UUID.
     *
     * @param uuid Die UUID.
     * @return Ein Optional mit der Entity.
     */
    Optional<E> findByUuid(Long uuid);

    /**
     * Löscht eine Entity anhand ihrer fachlichen UUID.
     *
     * @param uuid Die UUID.
     */
    void deleteByUuid(Long uuid);
}
