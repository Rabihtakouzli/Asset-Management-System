package de.uni_bremen.cs.swp.bokerfi.service;

import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.annotation.Generated;
import de.uni_bremen.cs.swp.bokerfi.model.*;
import de.uni_bremen.cs.swp.bokerfi.persistence.AssetAssignmentRepository;
import de.uni_bremen.cs.swp.bokerfi.persistence.AssetRepository;
import de.uni_bremen.cs.swp.bokerfi.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * Service für die Geschäftslogik rund um Assets.
 * Verwaltet den Lebenszyklus von Assets (Erstellen, Zuweisen, Statusänderungen,
 * etc.).
 */
@Service
@Transactional
public class AssetService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AssetService.class);

    private final AssetRepository assetRepository;
    private final AssetAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final de.uni_bremen.cs.swp.bokerfi.persistence.AssetTypeRepository assetTypeRepository;
    private final de.uni_bremen.cs.swp.bokerfi.persistence.LocationRepository locationRepository;
    private final NotificationService notificationService;

    public AssetService(AssetRepository assetRepository, AssetAssignmentRepository assignmentRepository,
            UserRepository userRepository,
            de.uni_bremen.cs.swp.bokerfi.persistence.AssetTypeRepository assetTypeRepository,
            de.uni_bremen.cs.swp.bokerfi.persistence.LocationRepository locationRepository,
            NotificationService notificationService) {
        this.assetRepository = assetRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.assetTypeRepository = assetTypeRepository;
        this.locationRepository = locationRepository;
        this.notificationService = notificationService;
    }

    /**
     * Erstellt ein neues Asset.
     * Prüft, ob Inventarnummer bereits existiert und ob verknüpfte Entitäten (Typ,
     * Standort) vorhanden sind.
     *
     * @param dto Die Daten für das neue Asset.
     * @return Das erstellte und gespeicherte Asset.
     */
    @Generated
    public Asset createAsset(de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate dto) {
        if (assetRepository.existsByInventoryNumber(dto.inventoryNumber())) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
        }

        java.util.Optional<AssetType> typeOpt = assetTypeRepository
                .findById(java.util.Objects.requireNonNull(dto.assetTypeId()));
        if (typeOpt.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        AssetType type = typeOpt.get();

        Location location = null;
        if (dto.locationId() != null) {
            java.util.Optional<Location> locOpt = locationRepository
                    .findById(java.util.Objects.requireNonNull(dto.locationId()));
            if (locOpt.isEmpty()) {
                throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
            }
            location = locOpt.get();
        }

        Asset asset = new Asset();
        asset.setInventoryNumber(dto.inventoryNumber());
        asset.setName(dto.name());
        asset.setType(type);
        asset.setLocation(location);
        asset.setPurchaseDate(dto.purchaseDate());
        asset.setPurchaseDate(dto.purchaseDate());
        asset.setWarrantyEnd(dto.warrantyEnd());
        asset.setCondition(dto.condition());
        asset.setModel(dto.model());
        asset.setDescription(dto.description());
        asset.setSection(dto.section());

        return assetRepository.save(asset);
    }

    /**
     * Aktualisiert ein bestehendes Asset.
     *
     * @param id  Die ID des zu aktualisierenden Assets.
     * @param dto Die neuen Daten.
     * @return Das aktualisierte Asset.
     */
    public Asset updateAsset(Long id, de.uni_bremen.cs.swp.bokerfi.dto.AssetUpdate dto) {
        Asset asset = getAsset(id);

        if (dto.inventoryNumber() != null && !dto.inventoryNumber().equals(asset.getInventoryNumber())) {
            if (assetRepository.existsByInventoryNumber(dto.inventoryNumber())) {
                throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
            }
            asset.setInventoryNumber(dto.inventoryNumber());
        }

        if (dto.name() != null)
            asset.setName(dto.name());

        if (dto.assetTypeId() != null) {
            AssetType type = assetTypeRepository.findById(java.util.Objects.requireNonNull(dto.assetTypeId()))
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
            asset.setType(type);
        }

        if (dto.locationId() != null) {
            Location location = locationRepository.findById(java.util.Objects.requireNonNull(dto.locationId()))
                    .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
            asset.setLocation(location);
        }

        if (dto.purchaseDate() != null)
            asset.setPurchaseDate(dto.purchaseDate());

        if (dto.warrantyEnd() != null)
            asset.setWarrantyEnd(dto.warrantyEnd());

        if (dto.condition() != null)
            asset.setCondition(dto.condition());

        if (dto.model() != null)
            asset.setModel(dto.model());
        if (dto.description() != null)
            asset.setDescription(dto.description());
        if (dto.section() != null)
            asset.setSection(dto.section());

        if (dto.status() != null) {
            log.warn("Manual status override for asset {} to {}", id, dto.status());
            asset.setStatus(dto.status());
        }

        return assetRepository.save(java.util.Objects.requireNonNull(asset));
    }

    /**
     * Ruft ein Asset anhand der ID ab.
     *
     * @param id Die ID des Assets.
     * @return Das Asset.
     * @throws BokerfiException wenn das Asset nicht existiert.
     */
    @Generated
    public Asset getAsset(Long id) {
        log.info("Fetching asset with ID: {}", id);
        java.util.Optional<Asset> opt = assetRepository.findById(java.util.Objects.requireNonNull(id));
        if (opt.isEmpty()) {
            log.error("Asset with ID: {} not found", id);
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        return opt.get();
    }

    /**
     * Weist ein Asset einem Benutzer zu (über ID).
     *
     * @param assetId Die ID des Assets.
     * @param userId  Die ID des Benutzers.
     */
    @Generated
    public void assignAsset(Long assetId, Long userId) {
        assignAsset(assetId, userId, null, null);
    }

    /**
     * Weist ein Asset einem Benutzer zu (über ID) mit Frist.
     *
     * @param assetId        Die ID des Assets.
     * @param userId         Die ID des Benutzers.
     * @param returnDeadline Das Rückgabedatum.
     */
    public void assignAsset(Long assetId, Long userId, LocalDateTime returnDeadline) {
        assignAsset(assetId, userId, null, returnDeadline);
    }

    /**
     * Weist ein Asset einem Benutzer zu mit Startdatum und Frist.
     *
     * @param assetId        Die ID des Assets.
     * @param userId         Die ID des Benutzers.
     * @param startsAt       Das Zuweisungsdatum.
     * @param returnDeadline Das Rückgabedatum.
     */
    public void assignAsset(Long assetId, Long userId, LocalDateTime startsAt, LocalDateTime returnDeadline) {
        java.util.Optional<Asset> assetOpt = assetRepository.findById(java.util.Objects.requireNonNull(assetId));
        if (assetOpt.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        Asset asset = assetOpt.get();

        // Check if already assigned or not in stock
        if (asset.getStatus() != AssetStatus.IN_STOCK && asset.getStatus() != AssetStatus.READY_FOR_INITIAL_PICKUP) {
            // If not in stock and not ready for pickup, it's an illegal transition (e.g.
            // already assigned or lost)
            log.warn("Cannot assign asset in status {}", asset.getStatus());
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        java.util.Optional<User> userOpt = userRepository.findById(java.util.Objects.requireNonNull(userId));
        if (userOpt.isEmpty()) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        User user = userOpt.get();

        try {
            AssetAssignment assignment = new AssetAssignment();
            assignment.setAsset(asset);
            assignment.setUser(user);
            assignment.setStartsAt(startsAt != null ? startsAt : LocalDateTime.now());
            assignment.setReturnDeadline(returnDeadline);
            assignment.setActive(false);
            assignmentRepository.save(assignment);

            asset.setAssignee(user);
            asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
            assetRepository.save(asset);

            notificationService.sendAssignmentNotification(user, asset, returnDeadline);
        } catch (Exception e) {
            log.error("Error during asset assignment for asset {}: {}", assetId, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Weist ein Asset einem Benutzer zu (über UUID als String).
     *
     * @param assetId  Die ID des Assets.
     * @param userUuid Die UUID des Benutzers als String.
     */
    public void assignAsset(Long assetId, String userUuid) {
        assignAsset(assetId, userUuid, null);
    }

    /**
     * Weist ein Asset einem Benutzer zu (über UUID als String).
     *
     * @param assetId        Die ID des Assets.
     * @param userUuid       Die UUID des Benutzers als String.
     * @param returnDeadline Die Rückgabefrist.
     */
    public void assignAsset(Long assetId, String userUuid, LocalDateTime returnDeadline) {
        assignAsset(assetId, userUuid, null, returnDeadline);
    }

    /**
     * Weist ein Asset einem Benutzer zu mit Startdatum und Frist.
     *
     * @param assetId        Die ID des Assets.
     * @param userUuid       Die UUID des Benutzers.
     * @param startsAt       Das Startdatum.
     * @param returnDeadline Die Frist.
     */
    public void assignAsset(Long assetId, String userUuid, LocalDateTime startsAt, LocalDateTime returnDeadline) {
        log.info("Attempting to assign asset {} to userUuid string: {}", assetId, userUuid);
        if (userUuid == null) {
            log.error("userUuid is null");
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        try {
            Long uuid = Long.parseLong(userUuid);
            log.info("Parsed userUuid to Long: {}", uuid);

            java.util.Optional<User> userOpt = userRepository.findByUuid(uuid);
            if (userOpt.isEmpty()) {
                log.error("User with UUID {} not found in DB", uuid);
                throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
            }
            User user = userOpt.get();
            assignAsset(assetId, user.getId(), startsAt, returnDeadline);
        } catch (NumberFormatException e) {
            log.error("Failed to parse userUuid '{}' as Long. Error: {}", userUuid, e.getMessage());
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
    }

    /**
     * Bestätigt die Übergabe eines Assets an einen Mitarbeiter.
     * Setzt den Status auf ASSIGNED und aktiviert die Zuweisung.
     *
     * @param assetId Die ID des Assets.
     */
    public void confirmHandover(Long assetId) {
        log.info("Confirming handover for assetId: {}", assetId);
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.READY_FOR_INITIAL_PICKUP &&
                asset.getStatus() != AssetStatus.READY_FOR_REPAIR_PICKUP) {
            log.error("Illegal transition for handover from state: {}", asset.getStatus());
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        java.util.List<AssetAssignment> sorted = assignmentRepository.findByAssetOrderByStartsAtDesc(asset);
        AssetAssignment assignment = null;
        for (AssetAssignment a : sorted) {
            if (!a.isActive() && a.getReturnedAt() == null) {
                assignment = a;
                break;
            }
        }

        if (assignment == null) {
            if (asset.getStatus() == AssetStatus.READY_FOR_REPAIR_PICKUP && asset.getAssignee() != null) {
                assignment = new AssetAssignment();
                assignment.setAsset(asset);
                assignment.setUser(asset.getAssignee());
                assignment.setStartsAt(LocalDateTime.now());
                assignment.setActive(true);

                // Restore return deadline from previous assignment if available
                LocalDateTime previousDeadline = sorted.stream()
                        .filter(a -> a.getReturnedAt() != null)
                        .findFirst()
                        .map(AssetAssignment::getReturnDeadline)
                        .orElse(null);
                assignment.setReturnDeadline(previousDeadline);

                assignmentRepository.save(assignment);
            } else {
                // Fallback: Check if there is an ACTIVE assignment for the current assignee.
                // If so, we assume it was auto-activated (legacy bug) and just proceed to
                // update status.
                boolean hasActive = sorted.stream()
                        .anyMatch(a -> a.isActive() && a.getUser() != null && a.getUser().equals(asset.getAssignee()));
                if (!hasActive) {
                    log.error("No pending or active assignment found for assetId: {}", assetId);
                    throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
                }
                log.warn("Found active assignment for handover, assuming legacy data and proceeding.");
            }
        } else {
            if (assignment.getReturnDeadline() == null) {

                LocalDateTime previousDeadline = sorted.stream()
                        .filter(a -> a.getReturnedAt() != null)
                        .findFirst()
                        .map(AssetAssignment::getReturnDeadline)
                        .orElse(null);
                assignment.setReturnDeadline(previousDeadline);
            }
            assignment.setActive(true);
            assignmentRepository.save(assignment);
        }

        asset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(asset);
    }

    /**
     * Meldet einen Defekt für ein Asset (durch Mitarbeiter oder Manager).
     *
     * @param assetId Die ID des Assets.
     * @param reason  Der Grund/Beschreibung des Defekts.
     */
    public void reportDefect(Long assetId, String reason) {
        Asset asset = getAsset(assetId);
        // Erlaubt für ASSIGNED (Mitarbeiter meldet)
        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        // Logik: Defekt gemeldet -> Warte auf Reparatur-Rückgabe
        asset.setStatus(AssetStatus.WAITING_FOR_REPAIR_RETURN);
        asset.setCondition("DEFECT_REPORTED: " + reason);
        assetRepository.save(asset);

        // Benachrichtige Manager (hier nur Log)
        log.warn("DEFECT REPORTED for Asset {}: {}", asset.getInventoryNumber(), reason);
    }

    /**
     * Markiert ein Asset als verloren gemeldet.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void markAssetAsLost(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.MARKED_LOST);
        assetRepository.save(asset);
    }

    /**
     * Bestätigt, dass ein Asset tatsächlich verloren ist.
     * Beendet die aktive Zuweisung.
     *
     * @param assetId Die ID des Assets.
     */
    /**
     * Bestätigt, dass ein Asset tatsächlich verloren ist.
     * Beendet die aktive Zuweisung.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void confirmAssetLost(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.MARKED_LOST) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        java.util.List<AssetAssignment> activeAssignments = assignmentRepository.findByAssetAndActiveTrue(asset);
        for (AssetAssignment a : activeAssignments) {
            a.setActive(false);
            a.setReturnedAt(LocalDateTime.now());
            assignmentRepository.save(a);
        }

        asset.setAssignee(null); // Clear assignee
        asset.setStatus(AssetStatus.LOST);
        assetRepository.save(asset);
    }

    /**
     * Markiert, dass ein Asset zur Reparatur zurückgegeben werden soll.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void markAssetForRepairReturn(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.WAITING_FOR_REPAIR_RETURN);
        assetRepository.save(asset);
    }

    /**
     * Bestätigt den Eingang eines Assets zur Reparatur.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void confirmAssetRepairReturn(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.WAITING_FOR_REPAIR_RETURN) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        // Repair return means it's back in IT hands.
        // We keep the assignee so we can notify them when it's ready again.

        java.util.List<AssetAssignment> activeAssignments = assignmentRepository.findByAssetAndActiveTrue(asset);
        for (AssetAssignment a : activeAssignments) {
            a.setActive(false);
            a.setReturnedAt(LocalDateTime.now());
            assignmentRepository.save(a);
        }

        asset.setStatus(AssetStatus.RETURNED_REPAIR);
        assetRepository.save(asset);
    }

    /**
     * Startet den Reparaturprozess (Wartung).
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void beginRepairMaintenance(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.RETURNED_REPAIR) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.MAINTENANCE_REPAIR);
        assetRepository.save(asset);
    }

    /**
     * Startet eine geplante Wartung (Checkup) für ein Asset im Bestand.
     *
     * @param assetId Die ID des Assets.
     */
    public void beginScheduledMaintenance(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.IN_STOCK) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.MAINTENANCE_FINAL);
        assetRepository.save(asset);
    }

    /**
     * Schließt die Reparatur ab. Das Asset ist bereit zur Abholung.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void finishRepair(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.MAINTENANCE_REPAIR && asset.getStatus() != AssetStatus.MAINTENANCE_FINAL) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        boolean wasScheduled = asset.getStatus() == AssetStatus.MAINTENANCE_FINAL;
        asset.setStatus(wasScheduled ? AssetStatus.IN_STOCK : AssetStatus.READY_FOR_REPAIR_PICKUP);

        if (!wasScheduled && asset.getAssignee() != null) {
            notificationService.sendAvailabilityNotification(asset.getAssignee(), asset);
        }

        // If it was scheduled maintenance, we clear assignee just in case,
        // if it was a repair, we keep it for pickup confirmation logic later.
        if (wasScheduled)
            asset.setAssignee(null);

        assetRepository.save(asset);
    }

    /**
     * Markiert ein Asset für die endgültige Rückgabe (z.B. Mitarbeiter verlässt
     * Unternehmen).
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void markAssetForFinalReturn(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.WAITING_FOR_FINAL_RETURN);
        assetRepository.save(asset);
    }

    /**
     * Bestätigt die endgültige Rückgabe. Beendet die Zuweisung.
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void confirmAssetFinalReturn(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.WAITING_FOR_FINAL_RETURN) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        java.util.List<AssetAssignment> activeAssignments = assignmentRepository.findByAssetAndActiveTrue(asset);
        for (AssetAssignment a : activeAssignments) {
            a.setActive(false);
            a.setReturnedAt(LocalDateTime.now());
            assignmentRepository.save(a);
        }

        asset.setAssignee(null); // Clear assignee
        asset.setStatus(AssetStatus.RETURNED_FINAL);
        assetRepository.save(asset);
    }

    /**
     * Beginnt die Wartung nach der endgültigen Rückgabe (Prüfung des Geräts).
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void beginFinalMaintenance(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.RETURNED_FINAL) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.MAINTENANCE_FINAL);
        assetRepository.save(asset);
    }

    /**
     * Legt das Asset zurück in den Bestand (Lager).
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void restock(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() != AssetStatus.MAINTENANCE_FINAL) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }
        asset.setStatus(AssetStatus.IN_STOCK);
        assetRepository.save(asset);
    }

    /**
     * Direktes Zurückgeben eines Assets in den Bestand.
     *
     * @param assetId Die ID des Assets.
     */
    public void returnAsset(Long assetId) {
        Asset asset = getAsset(assetId);
        // Beende aktive Zuweisung, falls vorhanden
        java.util.List<AssetAssignment> activeAssignments = assignmentRepository.findByAssetAndActiveTrue(asset);
        for (AssetAssignment a : activeAssignments) {
            a.setActive(false);
            a.setReturnedAt(LocalDateTime.now());
            assignmentRepository.save(a);
        }
        asset.setAssignee(null);
        asset.setStatus(AssetStatus.IN_STOCK);
        assetRepository.save(asset);
    }

    /**
     * Mustert ein Asset aus (Defekt, verkauft, etc.).
     *
     * @param assetId Die ID des Assets.
     */
    @Generated
    public void retireAsset(Long assetId) {
        Asset asset = getAsset(assetId);
        if (asset.getStatus() == AssetStatus.RETIRED || asset.getStatus() == AssetStatus.LOST) {
            throw new BokerfiException(BokerfiErrorCode.ILLEGAL_TRANSITION);
        }

        if (asset.getStatus() == AssetStatus.MAINTENANCE_REPAIR) {
            java.util.List<AssetAssignment> activeAssignments = assignmentRepository.findByAssetAndActiveTrue(asset);
            for (AssetAssignment a : activeAssignments) {
                a.setActive(false);
                a.setReturnedAt(LocalDateTime.now());
                assignmentRepository.save(a);
            }
        }

        asset.setAssignee(null); // Clear if any
        asset.setStatus(AssetStatus.RETIRED);
        assetRepository.save(asset);
    }

    /**
     * Findet alle Assets, die einem bestimmten Benutzer zugewiesen sind.
     *
     * @param assigneeId Die ID des Benutzers.
     * @return Liste der Assets.
     */
    @Generated
    public java.util.List<Asset> findByAssigneeId(Long assigneeId) {
        return assetRepository.findByAssignee_Id(assigneeId);
    }

    /**
     * Findet alle aktiven Zuweisungen für einen Benutzer.
     *
     * @param userId Die ID des Benutzers.
     * @return Liste der aktiven Zuweisungen.
     */
    public java.util.List<AssetAssignment> getActiveAssignments(Long userId) {
        return assignmentRepository.findActiveByUserId(userId);
    }

    /**
     * Findet einen Benutzer anhand der E-Mail-Adresse.
     * 
     * @param email Die E-Mail.
     * @return Der Benutzer.
     */
    @Generated
    public User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
    }

    /**
     * Ruft die Zuweisungshistorie eines Assets ab.
     *
     * @param assetId Die ID des Assets.
     * @return Liste der Zuweisungen.
     */
    @Generated
    public java.util.List<AssetAssignment> getAssignmentHistory(Long assetId) {
        Asset asset = getAsset(assetId);
        return assignmentRepository.findByAssetOrderByStartsAtDesc(asset);
    }
}
