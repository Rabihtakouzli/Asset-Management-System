package de.uni_bremen.cs.swp.bokerfi.persistence;

import de.uni_bremen.cs.swp.bokerfi.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository für den Zugriff auf Benutzerdaten in der Datenbank.
 */
@Repository
public interface UserRepository extends BaseRepository<User> {
    /**
     * Findet einen Benutzer anhand seiner E-Mail-Adresse (ignoriert
     * Groß-/Kleinschreibung).
     *
     * @param email Die E-Mail-Adresse.
     * @return Ein Optional mit dem Benutzer, falls gefunden.
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Prüft, ob ein Benutzer mit der angegebenen Personalnummer existiert.
     *
     * @param personnelNumber Die Personalnummer.
     * @return true, wenn existiert, sonst false.
     */
    boolean existsByPersonnelNumber(String personnelNumber);

    /**
     * Prüft, ob ein Benutzer mit der angegebenen E-Mail existiert.
     *
     * @param email Die E-Mail-Adresse.
     * @return true, wenn existiert, sonst false.
     */
    boolean existsByEmail(String email);

    /**
     * Findet einen Benutzer anhand der Personalnummer.
     *
     * @param personnelNumber Die Personalnummer.
     * @return Ein Optional mit dem Benutzer, falls gefunden.
     */
    Optional<User> findByPersonnelNumber(String personnelNumber);
}
