package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.*;
import io.hypersistence.tsid.TSID;

/**
 * Basisklasse für alle Datenbank-Entitäten.
 * Enthält ID, UUID und Version.
 */
@MappedSuperclass
public abstract class DBEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private Long uuid = TSID.fast().toLong();

    @Version
    private Long version;

    /**
     * Gibt die Datenbank-ID zurück.
     *
     * @return Die ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Setzt die Datenbank-ID.
     *
     * @param id Die ID.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gibt die eindeutige UUID als Long zurück.
     *
     * @return Die UUID.
     */
    public Long getUuid() {
        return uuid;
    }

    /**
     * Setzt die UUID.
     *
     * @param uuid Die UUID.
     */
    public void setUuid(Long uuid) {
        this.uuid = uuid;
    }

    /**
     * Gibt die Version für Optimistic Locking zurück.
     *
     * @return Die Version.
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Setzt die Version.
     *
     * @param version Die Version.
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        DBEntity dbEntity = (DBEntity) o;
        return uuid.equals(dbEntity.uuid);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(uuid);
    }
}
