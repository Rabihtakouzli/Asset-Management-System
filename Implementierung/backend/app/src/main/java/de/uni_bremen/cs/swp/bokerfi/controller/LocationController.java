package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.LocationCreate;
import de.uni_bremen.cs.swp.bokerfi.dto.LocationResponse;
import de.uni_bremen.cs.swp.bokerfi.dto.LocationUpdate;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.model.Location;
import de.uni_bremen.cs.swp.bokerfi.persistence.LocationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST-Controller für die Verwaltung von Standorten.
 * Ermöglicht das Erstellen, Auflisten und Bearbeiten von Standorten.
 */
@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationRepository repository;
    private final de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository assetRepository;

    public LocationController(LocationRepository repository,
            de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository assetRepository) {
        this.repository = repository;
        this.assetRepository = assetRepository;
    }

    // ... existing list method ...

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        if (!repository.existsById(id)) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        if (assetRepository.countByLocation_Id(id) > 0) {
            throw new BokerfiException(BokerfiErrorCode.CONFLICT);
        }
        repository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Ruft eine Liste aller Standorte ab.
     *
     * @return Eine Liste von Standorten.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<LocationResponse>> listLocations() {
        return ResponseEntity.ok(repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList()));
    }

    /**
     * Ruft einen spezifischen Standort anhand seiner ID ab.
     *
     * @param id Die ID des Standorts.
     * @return Der Standort oder Fehler, wenn nicht gefunden.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        return repository.findById(id)
                .map(java.util.Objects::requireNonNull)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
    }

    /**
     * Erstellt einen neuen Standort.
     *
     * @param dto Daten für den neuen Standort.
     * @return Der erstellte Standort.
     */
    @PostMapping
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<LocationResponse> createLocation(@RequestBody LocationCreate dto) {
        if (repository.findByName(dto.name()).isPresent()) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
        }

        Location location = new Location();
        location.setName(dto.name());
        location.setDescription(dto.description());
        if (dto.sections() != null) {
            location.setSections(dto.sections());
        }

        location = repository.save(location);
        java.net.URI uri = java.net.URI.create("/api/v1/locations/" + location.getId());
        return ResponseEntity.created(java.util.Objects.requireNonNull(uri))
                .body(mapToResponse(location));
    }

    /**
     * Alternativer Endpunkt zum Erstellen (Trailing Slash).
     *
     * @param dto Daten für den neuen Standort.
     * @return Der erstellte Standort.
     */
    @PostMapping("/")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<LocationResponse> createLocationWithSlash(@RequestBody LocationCreate dto) {
        return createLocation(dto);
    }

    /**
     * Aktualisiert einen Standort teilweise (PATCH).
     *
     * @param id  Die ID des Standorts.
     * @param dto Die neuen Daten.
     * @return Der aktualisierte Standort.
     */
    @PatchMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<LocationResponse> updateLocationPatch(@PathVariable Long id,
            @RequestBody LocationUpdate dto) {
        return updateLocation(id, dto);
    }

    /**
     * Aktualisiert einen Standort vollständig (PUT).
     *
     * @param id  Die ID des Standorts.
     * @param dto Die neuen Daten.
     * @return Der aktualisierte Standort.
     */
    @PutMapping("/{id}")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<LocationResponse> updateLocationPut(@PathVariable Long id, @RequestBody LocationUpdate dto) {
        return updateLocation(id, dto);
    }

    @SuppressWarnings("null")
    private ResponseEntity<LocationResponse> updateLocation(Long id, LocationUpdate dto) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        Location location = repository.findById(id)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (dto.name() != null) {
            if (!location.getName().equalsIgnoreCase(dto.name())) {
                if (repository.findByName(dto.name()).isPresent()) {
                    throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
                }
                location.setName(dto.name());
            }
        }
        if (dto.description() != null) {
            location.setDescription(dto.description());
        }
        if (dto.sections() != null) {
            location.setSections(dto.sections());
        }

        location = repository.save(location);
        java.util.Objects.requireNonNull(location);
        return ResponseEntity.ok(mapToResponse(location));
    }

    /**
     * Wandelt eine Location-Entität in ein DTO um.
     *
     * @param location Die Entität.
     * @return Das DTO.
     */
    private LocationResponse mapToResponse(@org.springframework.lang.NonNull Location location) {
        return new LocationResponse(
                location.getId(),
                location.getUuid(),
                location.getName(),
                location.getDescription(),
                location.getSections());
    }
}
