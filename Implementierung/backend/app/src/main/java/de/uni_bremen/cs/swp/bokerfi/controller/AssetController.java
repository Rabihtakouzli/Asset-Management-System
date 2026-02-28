package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate;
import de.uni_bremen.cs.swp.bokerfi.dto.AssetResponse;
import de.uni_bremen.cs.swp.bokerfi.dto.AssetUpdate;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.model.Asset;

import de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;

/**
 * REST-Controller für die Verwaltung von Assets.
 * Bietet Endpunkte für CRUD-Operationen sowie spezifische Statusübergänge.
 */
@RestController
@RequestMapping("/assets")
public class AssetController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AssetController.class);

    private final AssetRepository repository;
    private final de.uni_bremen.cs.swp.bokerfi.service.AssetService service;

    public AssetController(AssetRepository repository, de.uni_bremen.cs.swp.bokerfi.service.AssetService service) {
        this.repository = repository;
        this.service = service;
    }

    /**
     * Ruft eine Liste von Assets ab, optional gefiltert.
     *
     * @param locationId    Optional: Filter nach Standort-ID.
     * @param assigneeId    Optional: Filter nach Benutzer-ID.
     * @param SortBy        Optional: Sortierfeld (z.B. "locationId", "typeId").
     * @param sortDirection Optional: Sortierrichtung ("ASC" oder "DESC").
     * @param pageable      Paginierungsinformationen.
     * @return Eine Liste der gefundenen Assets.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<List<AssetResponse>> listAssets(
            @RequestParam(required = false) Long locationId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String SortBy,
            @RequestParam(required = false) String sortDirection,
            @org.springframework.data.web.SortDefault(sort = "id", direction = org.springframework.data.domain.Sort.Direction.ASC) Pageable pageable) {

        // Security check: Employees can only see their own assets
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        boolean isEmployeeOnly = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE"))
                &&
                !auth.getAuthorities().stream().anyMatch(
                        a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_MANAGER"));

        if (isEmployeeOnly) {
            de.uni_bremen.cs.swp.bokerfi.model.User currentUser = service.getUserByEmail(auth.getName());
            return ResponseEntity.ok(service.getActiveAssignments(currentUser.getId())
                    .stream()
                    .map(assignment -> mapToResponse(assignment.getAsset(),
                            assignment.getReturnDeadline() != null ? assignment.getReturnDeadline().toLocalDate()
                                    : null))
                    .collect(Collectors.toList()));
        }

        // Handle custom SortBy and sortDirection parameters from test suite
        if (SortBy != null && sortDirection != null) {
            org.springframework.data.domain.Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection)
                    ? org.springframework.data.domain.Sort.Direction.DESC
                    : org.springframework.data.domain.Sort.Direction.ASC;

            // Map DTO property names to entity property paths
            String property = SortBy;
            if ("locationId".equals(property))
                property = "location.id";
            if ("typeId".equals(property))
                property = "type.id";
            if ("assetTypeId".equals(property))
                property = "type.id";
            if ("assigneeId".equals(property))
                property = "assignee.id";

            pageable = org.springframework.data.domain.PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    org.springframework.data.domain.Sort.by(direction, property));
        } else {
            // Rewrite sort properties to match entity names if using standard Spring sort
            org.springframework.data.domain.Sort sort = pageable.getSort();
            List<org.springframework.data.domain.Sort.Order> orders = new java.util.ArrayList<>();
            for (org.springframework.data.domain.Sort.Order order : sort) {
                String prop = order.getProperty();
                if ("locationId".equals(prop))
                    prop = "location.id";
                if ("typeId".equals(prop))
                    prop = "type.id";
                if ("assetTypeId".equals(prop))
                    prop = "type.id";
                if ("assigneeId".equals(prop))
                    prop = "assignee.id";
                orders.add(new org.springframework.data.domain.Sort.Order(order.getDirection(), prop));
            }

            pageable = org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    org.springframework.data.domain.Sort.by(orders));
        }

        if (assigneeId != null) {
            return ResponseEntity.ok(service.findByAssigneeId(assigneeId)
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList()));
        }

        return ResponseEntity.ok(repository.findAllFiltered(locationId, assigneeId, pageable)
                .map(this::mapToResponse)
                .getContent());
    }

    /**
     * Ruft ein einzelnes Asset anhand seiner ID ab.
     *
     * @param id Die ID des Assets.
     * @return Das gefundenen Asset.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetResponse> getAssetById(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        return repository.findById(id)
                .map(this::mapToResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
    }

    /**
     * Erstellt ein neues Asset.
     *
     * @param dto Die Daten für das neue Asset.
     * @return Das erstellte Asset.
     */
    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetResponse> createAsset(@jakarta.validation.Valid @RequestBody AssetCreate dto) {
        // Handle alias logic if needed for tests sending requests to "/"
        Asset asset = service.createAsset(dto);
        java.net.URI location = java.net.URI.create("/api/v1/assets/" + asset.getId());
        return ResponseEntity.created(java.util.Objects.requireNonNull(location))
                .body(mapToResponse(asset));
    }

    // Alias for trailing slash
    /**
     * Alternativer Endpunkt zum Erstellen eines Assets (Trailing Slash).
     *
     * @param dto Die Daten für das neue Asset.
     * @return Das erstellte Asset.
     */
    @PostMapping("/")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetResponse> createAssetWithSlash(@RequestBody AssetCreate dto) {
        return createAsset(dto);
    }

    /**
     * Weist ein Asset direkt einem Benutzer zu.
     *
     * @param id     Die ID des Assets.
     * @param userId Die ID des Benutzers.
     * @return Leere Antwort bei Erfolg.
     */
    @PutMapping("/{id}/assignee/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> assignAssetToUser(@PathVariable Long id, @PathVariable Long userId) {
        service.assignAsset(id, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Weist ein Asset einem Benutzer zu (über DTO).
     *
     * @param id  Die ID des Assets.
     * @param dto Enthält die ID oder UUID des Benutzers.
     * @return Eine Map mit der UUID des Assets oder eine leere Antwort.
     */
    @RequestMapping(value = { "/{id}/assignment", "/{id}/assign" }, method = { RequestMethod.POST, RequestMethod.PUT,
            RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<java.util.Map<String, Object>> assignAsset(@PathVariable Long id,
            @RequestBody de.uni_bremen.cs.swp.bokerfi.dto.AssetAssignmentCreate dto) {
        log.info("Received assignment request for asset {}. DTO: {}", id, dto);

        // Retrieve asset first to get the mapped entity (needed for UUID return if
        // mapped)
        de.uni_bremen.cs.swp.bokerfi.model.Asset asset = service.getAsset(id);

        if (dto.userId() != null) {
            service.assignAsset(id, dto.userId(), dto.startsAt(), dto.endsAt());
        } else if (dto.userUuid() != null) {
            service.assignAsset(id, dto.userUuid(), dto.startsAt(), dto.endsAt());
        } else {
            throw new IllegalArgumentException("Either userId or userUuid must be provided");
        }

        // Return the asset UUID (String) and ID
        return ResponseEntity.ok(java.util.Map.of(
                "message", "Asset assigned successfully",
                "id", asset.getId(),
                "uuid", asset.getUuid().toString()));
    }

    /**
     * Bestätigt die Übergabe eines Assets.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/handover", "/{id}/confirm-handover", "/{id}/accept-handover" }, method = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<Void> confirmHandover(@PathVariable Long id) {
        service.confirmHandover(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Markiert ein Asset als verloren.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/lost", "/{id}/mark-lost" }, method = { RequestMethod.POST, RequestMethod.PUT,
            RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public ResponseEntity<Void> markAssetAsLost(@PathVariable Long id) {
        // Removed consumes constraint to avoid 415 on missing Content-Type
        service.markAssetAsLost(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Bestätigt den Verlust eines Assets.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/lost/confirm", "/{id}/confirm-lost" }, method = { RequestMethod.POST,
            RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> confirmAssetLost(@PathVariable Long id) {
        service.confirmAssetLost(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Markiert ein Asset für die Rückgabe zur Reparatur.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/repair-return", "/{id}/mark-repair-return",
            "/{id}/mark-for-repair-return" }, method = { RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> markAssetForRepairReturn(@PathVariable Long id) {
        service.markAssetForRepairReturn(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Bestätigt die Rückgabe eines Assets zur Reparatur.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/repair-return/confirm", "/{id}/confirm-repair-return" }, method = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> confirmAssetRepairReturn(@PathVariable Long id) {
        service.confirmAssetRepairReturn(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Meldet einen Defekt (für Mitarbeiter).
     *
     * @param id     Die ID des Assets.
     * @param reason Der Grund (Body-String).
     * @return Leere Antwort.
     */
    @PostMapping(value = "/{id}/report-defect")
    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    public ResponseEntity<Void> reportDefect(@PathVariable Long id, @RequestBody String reason) {
        service.reportDefect(id, reason);
        return ResponseEntity.ok().build();
    }

    /**
     * Beginnt die Wartung oder Reparatur eines Assets.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/repair-maintenance", "/{id}/begin-repair-maintenance",
            "/{id}/maintenance/start" }, method = { RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> beginRepairMaintenance(@PathVariable Long id) {
        service.beginRepairMaintenance(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Startet eine geplante Wartung (Checkup) für ein Asset.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @PostMapping("/{id}/begin-scheduled-maintenance")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> beginScheduledMaintenance(@PathVariable Long id) {
        service.beginScheduledMaintenance(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Beendet die Reparatur eines Assets.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/repair-maintenance/finish", "/{id}/maintenance/finish",
            "/{id}/finish-repair" }, method = { RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> finishRepair(@PathVariable Long id) {
        service.finishRepair(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Markiert ein Asset für die endgültige Rückgabe.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/final-return", "/{id}/mark-for-final-return", "/{id}/return" }, method = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> markAssetForFinalReturn(@PathVariable Long id) {
        service.markAssetForFinalReturn(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Direktes Zurückgeben eines Assets in den Bestand.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @PostMapping("/{id}/return-direct")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> returnAssetDirect(@PathVariable Long id) {
        service.returnAsset(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Bestätigt die endgültige Rückgabe eines Assets.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/final-return/confirm", "/{id}/confirm-final-return" }, method = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> confirmAssetFinalReturn(@PathVariable Long id) {
        service.confirmAssetFinalReturn(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Beginnt die Wartung nach der endgültigen Rückgabe.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/final-maintenance", "/{id}/begin-final-maintenance" }, method = {
            RequestMethod.POST,
            RequestMethod.PUT,
            RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> beginFinalMaintenance(@PathVariable Long id) {
        service.beginFinalMaintenance(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Legt das Asset wieder in den Bestand (Lager).
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = { "/{id}/restock", "/{id}/confirm-restock", "/{id}/return-to-stock" }, method = {
            RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> restock(@PathVariable Long id) {
        service.restock(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Mustert ein Asset aus (Retire).
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @RequestMapping(value = "/{id}/retire", method = { RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH })
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> retireAsset(@PathVariable Long id) {
        service.retireAsset(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Aktualisiert ein Asset teilweise (PATCH).
     *
     * @param id  Die ID des Assets.
     * @param dto Die zu aktualisierenden Daten.
     * @return Das aktualisierte Asset.
     */
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetResponse> updateAssetPatch(@PathVariable Long id, @RequestBody AssetUpdate dto) {
        return updateAsset(id, dto);
    }

    /**
     * Aktualisiert ein Asset vollständig (PUT).
     *
     * @param id  Die ID des Assets.
     * @param dto Die neuen Daten.
     * @return Das aktualisierte Asset.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<AssetResponse> updateAssetPut(@PathVariable Long id, @RequestBody AssetUpdate dto) {
        return updateAsset(id, dto);
    }

    private ResponseEntity<AssetResponse> updateAsset(Long id, AssetUpdate dto) {
        Asset asset = service.updateAsset(id, dto);
        return ResponseEntity.ok(mapToResponse(asset));
    }

    /**
     * Löscht ein Asset unwiderruflich.
     *
     * @param id Die ID des Assets.
     * @return Leere Antwort bei Erfolg.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        java.util.Objects.requireNonNull(id, "ID must not be null");
        if (!repository.existsById(id)) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ruft die Zuweisungshistorie eines Assets ab.
     *
     * @param id Die ID des Assets.
     * @return Liste der Zuweisungen.
     */
    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<de.uni_bremen.cs.swp.bokerfi.dto.AssignmentHistoryResponse>> getAssetHistory(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getAssignmentHistory(id).stream()
                .map(a -> new de.uni_bremen.cs.swp.bokerfi.dto.AssignmentHistoryResponse(
                        a.getId(),
                        a.getUser().getFirstName() + " " + a.getUser().getLastName(),
                        a.getStartsAt(),
                        a.getReturnDeadline(),
                        a.getReturnedAt(),
                        a.isActive()))
                .collect(Collectors.toList()));
    }

    private de.uni_bremen.cs.swp.bokerfi.dto.AssetResponse mapToResponse(Asset asset) {
        return mapToResponse(asset, null);
    }

    private de.uni_bremen.cs.swp.bokerfi.dto.AssetResponse mapToResponse(Asset asset,
            java.time.LocalDate returnDeadline) {
        if (asset == null)
            return null;

        de.uni_bremen.cs.swp.bokerfi.dto.AssetTypeResponse typeRes = asset.getType() != null
                ? new de.uni_bremen.cs.swp.bokerfi.dto.AssetTypeResponse(
                        asset.getType().getId(),
                        asset.getType().getUuid(),
                        asset.getType().getName(),
                        asset.getType().getDescription())
                : null;

        de.uni_bremen.cs.swp.bokerfi.dto.LocationResponse locRes = asset.getLocation() != null
                ? new de.uni_bremen.cs.swp.bokerfi.dto.LocationResponse(
                        asset.getLocation().getId(),
                        asset.getLocation().getUuid(),
                        asset.getLocation().getName(),
                        asset.getLocation().getDescription(),
                        asset.getLocation().getSections())
                : null;

        de.uni_bremen.cs.swp.bokerfi.dto.UserResponse assigneeRes = asset.getAssignee() != null
                ? new de.uni_bremen.cs.swp.bokerfi.dto.UserResponse(
                        asset.getAssignee().getId(),
                        asset.getAssignee().getUuid(),
                        asset.getAssignee().getFirstName(),
                        asset.getAssignee().getLastName(),
                        asset.getAssignee().getEmail(),
                        asset.getAssignee().getPersonnelNumber(),
                        asset.getAssignee().getRole(),
                        java.util.Collections.singletonList(asset.getAssignee().getRole()),
                        asset.getAssignee().isActive(),
                        asset.getAssignee().getBirthDate())
                : null;

        return new de.uni_bremen.cs.swp.bokerfi.dto.AssetResponse(
                asset.getId(),
                asset.getUuid(),
                asset.getInventoryNumber(),
                asset.getName(),
                typeRes,
                locRes,
                asset.getPurchaseDate(),
                asset.getWarrantyEnd(),
                asset.getCondition(),
                asset.getModel(),
                asset.getDescription(),
                asset.getSection(),
                asset.getStatus(),
                assigneeRes,
                returnDeadline);
    }
}
