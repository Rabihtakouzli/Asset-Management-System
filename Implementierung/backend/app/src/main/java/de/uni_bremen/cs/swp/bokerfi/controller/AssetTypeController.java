package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.AssetTypeCreate;
import de.uni_bremen.cs.swp.bokerfi.dto.AssetTypeResponse;
import de.uni_bremen.cs.swp.bokerfi.dto.AssetTypeUpdate;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.model.AssetType;
import de.uni_bremen.cs.swp.bokerfi.persistence.AssetTypeRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-Controller für die Verwaltung von Asset-Typen.
 * Ermöglicht das Anlegen, Bearbeiten, Abrufen und Löschen von Typen.
 */
@RestController
@RequestMapping("/assets/types")
public class AssetTypeController {

    private final AssetTypeRepository repository;
    private final de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository assetRepository;

    public AssetTypeController(AssetTypeRepository repository,
            de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository assetRepository) {
        this.repository = repository;
        this.assetRepository = assetRepository;
    }

    // ... existing list method ...

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        if (!repository.existsById(id)) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        if (assetRepository.countByType_Id(id) > 0) {
            throw new BokerfiException(BokerfiErrorCode.CONFLICT);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ruft eine Liste aller Asset-Typen ab.
     *
     * @param sort Sortierungsoptionen (standardmäßig nach ID absteigend).
     * @return Eine Liste von Asset-Typen als DTOs.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<AssetTypeResponse>> list(
            @org.springframework.data.web.SortDefault.SortDefaults({
                    @org.springframework.data.web.SortDefault(sort = "id", direction = org.springframework.data.domain.Sort.Direction.DESC)
            }) org.springframework.data.domain.Sort sort) {
        java.util.Objects.requireNonNull(sort, "Sort must not be null");
        return ResponseEntity.ok(
                repository.findAll(sort).stream().map(this::map).toList());
    }

    /**
     * Ruft einen einzelnen Asset-Typ anhand der ID ab.
     *
     * @param id Die ID des Asset-Typs.
     * @return Der gefundene Asset-Typ oder ein Fehler, falls nicht gefunden.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetTypeResponse> get(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        AssetType type = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        return ResponseEntity.ok(map(java.util.Objects.requireNonNull(type)));
    }

    /**
     * Erstellt einen neuen Asset-Typ.
     *
     * @param dto Die Daten für den neuen Asset-Typ.
     * @return Der erstellte Asset-Typ.
     */
    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetTypeResponse> create(@RequestBody AssetTypeCreate dto) {
        if (repository.existsByNameAndDescription(dto.name(), dto.description())) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
        }

        AssetType type = new AssetType();
        type.setName(dto.name());
        type.setDescription(dto.description());
        type = repository.save(type);

        java.net.URI location = java.net.URI.create("/api/v1/assets/types/" + type.getId());
        return ResponseEntity
                .created(java.util.Objects.requireNonNull(location))
                .body(map(type));
    }

    /**
     * Alternativer Endpunkt zum Erstellen (Trailing Slash).
     *
     * @param dto Daten für den neuen Asset-Typ.
     * @return Der erstellte Asset-Typ.
     */
    @PostMapping("/")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetTypeResponse> createWithSlash(@RequestBody AssetTypeCreate dto) {
        return create(dto);
    }

    /**
     * Aktualisiert einen Asset-Typ teilweise (PATCH).
     *
     * @param id  ID des Asset-Typs.
     * @param dto Update-Daten.
     * @return ResponseEntity mit dem aktualisierten Typ.
     */
    @PatchMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetTypeResponse> updatePatch(@PathVariable Long id, @RequestBody AssetTypeUpdate dto) {
        return update(id, dto);
    }

    /**
     * Aktualisiert einen Asset-Typ vollständig (PUT).
     *
     * @param id  ID des Asset-Typs.
     * @param dto Update-Daten.
     * @return ResponseEntity mit dem aktualisierten Typ.
     */
    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetTypeResponse> updatePut(@PathVariable Long id, @RequestBody AssetTypeUpdate dto) {
        return update(id, dto);
    }

    /**
     * Interne Methode zum Aktualisieren eines Asset-Typs.
     *
     * @param id  ID des Asset-Typs.
     * @param dto Update-Daten.
     * @return ResponseEntity mit dem aktualisierten Typ.
     */
    @SuppressWarnings("null")
    private ResponseEntity<AssetTypeResponse> update(Long id, AssetTypeUpdate dto) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        AssetType type = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        boolean changed = false;
        String newName = type.getName();
        String newDesc = type.getDescription();

        if (dto.name() != null && !dto.name().equals(type.getName())) {
            newName = dto.name();
            changed = true;
        }
        if (dto.description() != null && !java.util.Objects.equals(dto.description(), type.getDescription())) {
            newDesc = dto.description();
            changed = true;
        }

        if (changed) {
            if (repository.existsByNameAndDescription(newName, newDesc)) {
                throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
            }
            type.setName(newName);
            type.setDescription(newDesc);
            type = repository.save(type);
        }

        java.util.Objects.requireNonNull(type);
        return ResponseEntity.ok(map(type));
    }

    /**
     * Wandelt eine AssetTyp-Entität in ein Response-DTO um.
     *
     * @param t Die AssetTyp-Entität.
     * @return Das entsprechende DTO.
     */
    private AssetTypeResponse map(@org.springframework.lang.NonNull AssetType t) {
        return new AssetTypeResponse(t.getId(), t.getUuid(), t.getName(), t.getDescription());
    }
}
