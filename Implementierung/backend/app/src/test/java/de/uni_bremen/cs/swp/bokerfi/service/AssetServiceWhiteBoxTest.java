package de.uni_bremen.cs.swp.bokerfi.service;

import de.uni_bremen.cs.swp.bokerfi.dto.AssetUpdate;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.model.*;
import de.uni_bremen.cs.swp.bokerfi.persistence.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * White-Box-Tests für den {@link AssetService}.
 * <p>
 * Diese Testklasse verifiziert das Verhalten des AssetServices unter isolierten
 * Bedingungen (Unit-Tests)
 * mittels Mockito. Es wird eine 100%ige Branch-Coverage für kritische Methoden
 * angestrebt.
 */
@ExtendWith(MockitoExtension.class)
class AssetServiceWhiteBoxTest {

    @Mock
    AssetRepository assetRepository;
    @Mock
    AssetAssignmentRepository assignmentRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    AssetTypeRepository assetTypeRepository;
    @Mock
    LocationRepository locationRepository;
    @Mock
    NotificationService notificationService;

    @InjectMocks
    AssetService assetService;

    // ---------- confirmHandover ----------

    /**
     * Testet die erfolgreiche Bestätigung einer Übergabe für die erste Abholung
     * (Initial Pickup).
     * Erwartet, dass die Zuweisung aktiviert und der Asset-Status auf ASSIGNED
     * gesetzt wird.
     */
    @Test
    void confirmHandover_installPickup_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(false);
        assignment.setReturnedAt(null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(assignment));

        assetService.confirmHandover(1L);

        assertTrue(assignment.isActive());
        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
        verify(assignmentRepository).save(assignment);
        verify(assetRepository).save(asset);
    }

    /**
     * Testet, dass bei einer Reparatur-Abholung (Reuse) die ursprüngliche
     * Rückgabefrist
     * aus der Historie (vorherige Zuweisung) wiederhergestellt wird.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_repairPickup_restoresDeadline() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment previousAssignment = new AssetAssignment();
        previousAssignment.setActive(false);
        previousAssignment.setReturnedAt(LocalDateTime.now().minusDays(1)); // Returned
        LocalDateTime deadline = LocalDateTime.now().plusDays(10);
        previousAssignment.setReturnDeadline(deadline);
        previousAssignment.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(previousAssignment));

        assetService.confirmHandover(1L);

        verify(assignmentRepository).save(argThat(a -> a.isActive() &&
                a.getReturnDeadline().equals(deadline) &&
                a.getUser().equals(user)));
        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Testet, dass bei der Suche nach einer vorherigen Frist unvollständige (nicht
     * zurückgegebene)
     * Zuweisungen in der Historie übersprungen werden.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_repairPickup_skipsUnreturnedAssignment() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment unreturnedAssignment = new AssetAssignment();
        unreturnedAssignment.setReturnedAt(null); // Filter returns false

        AssetAssignment closedAssignment = new AssetAssignment();
        closedAssignment.setReturnedAt(LocalDateTime.now().minusDays(1)); // Filter returns true
        LocalDateTime deadline = LocalDateTime.now().plusDays(5);
        closedAssignment.setReturnDeadline(deadline);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset))
                .thenReturn(List.of(unreturnedAssignment, closedAssignment));

        assetService.confirmHandover(1L);

        verify(assignmentRepository).save(argThat(a -> {
            boolean active = a.isActive();
            boolean deadlineMatch = a.getReturnDeadline() != null && a.getReturnDeadline().equals(deadline);
            return active && deadlineMatch;
        }));
    }

    /**
     * Testet den Fall, dass keine vorherige Frist existiert (z.B. erste Reparatur
     * ohne Frist).
     * Die neue Zuweisung sollte ebenfalls keine Frist haben.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_repairPickup_noPreviousDeadline() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment previousAssignment = new AssetAssignment();
        previousAssignment.setActive(false);
        previousAssignment.setReturnedAt(LocalDateTime.now().minusDays(1));
        previousAssignment.setReturnDeadline(null); // No deadline previously
        previousAssignment.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(previousAssignment));

        assetService.confirmHandover(1L);

        verify(assignmentRepository).save(argThat(a -> a.isActive() &&
                a.getReturnDeadline() == null));
        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft, dass ein illegaler Übergang (z.B. von ASSIGNED) eine Exception wirft.
     */
    @Test
    void confirmHandover_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        BokerfiException ex = assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));

        assertEquals(BokerfiErrorCode.ILLEGAL_TRANSITION, ex.getErrorCode());
    }

    /**
     * Prüft, dass eine Exception fliegt, wenn nur aktive Zuweisungen gefunden
     * werden
     * (wir erwarten eine inaktive, die aktiviert werden soll).
     */
    @Test
    void confirmHandover_activeAssignmentFiltered() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        AssetAssignment activeAssignment = new AssetAssignment();
        activeAssignment.setActive(true);
        activeAssignment.setReturnedAt(null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(activeAssignment));

        BokerfiException ex = assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));
        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    /**
     * Prüft, dass eine Exception fliegt, wenn nur bereits zurückgegebene
     * Zuweisungen gefunden werden.
     */
    @Test
    void confirmHandover_returnedAssignmentFiltered() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        AssetAssignment returnedAssignment = new AssetAssignment();
        returnedAssignment.setActive(false);
        returnedAssignment.setReturnedAt(LocalDateTime.now());

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(returnedAssignment));

        BokerfiException ex = assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));
        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    /**
     * Prüft, dass eine Exception fliegt, wenn gar keine Zuweisung gefunden wird.
     */
    @Test
    void confirmHandover_noAssignment() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(Collections.emptyList());

        BokerfiException ex = assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));

        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    /**
     * Spezifischer Test für den Reuse-Pfad:
     * Verifiziert, dass bei Wiederverwendung einer Zuweisung die eigene (noch
     * unvollständige)
     * Instanz beim Suchen nach der Frist übersprungen wird und stattdessen eine
     * andere,
     * abgeschlossene Zuweisung herangezogen wird.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_reusePath_skipsSelf_and_RestoresFromOther() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);

        User user = new User();
        user.setId(99L);
        asset.setAssignee(user);

        AssetAssignment reusedAssignment = new AssetAssignment();
        reusedAssignment.setActive(false);
        reusedAssignment.setReturnedAt(null); // This makes it the "reused" one
        reusedAssignment.setUser(user);
        reusedAssignment.setReturnDeadline(null); // Wants restoration

        AssetAssignment otherClosedAssignment = new AssetAssignment();
        otherClosedAssignment.setReturnedAt(LocalDateTime.now());
        LocalDateTime deadline = LocalDateTime.now().plusDays(20);
        otherClosedAssignment.setReturnDeadline(deadline);
        otherClosedAssignment.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset))
                .thenReturn(List.of(reusedAssignment, otherClosedAssignment));
        when(assignmentRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        assetService.confirmHandover(1L);

        assertEquals(deadline, reusedAssignment.getReturnDeadline());
        assertTrue(reusedAssignment.isActive());
    }

    /**
     * Testet, dass eine bereits vorhandene Frist im Reuse-Pfad erhalten bleibt und
     * nicht überschrieben wird.
     */
    @Test
    void confirmHandover_reusePath_hasDeadline_preservesIt() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment reusedAssignment = new AssetAssignment();
        reusedAssignment.setActive(false);
        reusedAssignment.setReturnedAt(null);
        reusedAssignment.setUser(user);
        LocalDateTime existingDeadline = LocalDateTime.now().plusDays(10);
        reusedAssignment.setReturnDeadline(existingDeadline);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(reusedAssignment));

        assetService.confirmHandover(1L);

        assertEquals(existingDeadline, reusedAssignment.getReturnDeadline());
        assertTrue(reusedAssignment.isActive());
    }

    /**
     * Testet, dass bei einer neuen Zuweisung unvollständige Historien-Einträge
     * korrekt gefiltert und ignoriert werden.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_newAssignment_filtersUnreturnedHistory() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment activeOther = new AssetAssignment();
        activeOther.setActive(true);
        activeOther.setReturnedAt(null);
        User otherUser = new User();
        otherUser.setId(999L);
        activeOther.setUser(otherUser);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(activeOther));
        when(assignmentRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        assetService.confirmHandover(1L);

        verify(assignmentRepository).save(argThat(a -> a.getReturnDeadline() == null && a.getUser().equals(user)));
    }

    /**
     * Testet die Fallback-Logik, wenn keine Zuweisung gefunden wurde.
     * Prüft alle Zweige der Bedingung (isActive, User vorhanden, User matcht),
     * um 100% Branch-Coverage in der Lambda-Expression zu garantieren.
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_fallback_activeAssignmentCheck() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP); // Status erlaubt Eintritt in Logik

        User user = new User();
        user.setId(50L);
        asset.setAssignee(user);

        // Case 1: Inactive Assignment (Covers isActive() == false)
        AssetAssignment inactiveAssignment = new AssetAssignment();
        inactiveAssignment.setActive(false);

        // Case 2: Active, but User is null (Covers getUser() != null == false)
        AssetAssignment noUserAssignment = new AssetAssignment();
        noUserAssignment.setActive(true);
        noUserAssignment.setUser(null);

        // Case 3: Active, User exists, but Mismatch (Covers equals() == false)
        AssetAssignment mismatchUser = new AssetAssignment();
        mismatchUser.setActive(true);
        User otherUser = new User();
        otherUser.setId(51L);
        mismatchUser.setUser(otherUser);

        // Case 4: Active, User match -> Success (Covers all true)
        AssetAssignment matchUser = new AssetAssignment();
        matchUser.setActive(true);
        matchUser.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset))
                .thenReturn(List.of(inactiveAssignment, noUserAssignment, mismatchUser, matchUser));

        // Sollte log.warn auslösen, aber keine Exception
        assetService.confirmHandover(1L);
    }

    /**
     * Testet die erfolgreiche Zuweisung eines Assets an einen User mittels UUID.
     * Erwartet, dass der User korrekt gesetzt und gespeichert wird.
     */
    @Test
    void assignAsset_success() {
        User user = new User();
        user.setId(10L);
        user.setUuid(123L);

        Asset asset = new Asset();
        asset.setId(1L);

        when(userRepository.findByUuid(123L)).thenReturn(Optional.of(user));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        assetService.assignAsset(1L, "123");

        assertEquals(user, asset.getAssignee());
    }

    /**
     * Prüft, dass bei einer ungültigen (nicht parsable) UUID eine Exception
     * geworfen wird.
     */
    @Test
    void assignAsset_invalidUuid() {
        BokerfiException ex = assertThrows(BokerfiException.class,
                () -> assetService.assignAsset(1L, "abc"));

        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    /**
     * Prüft, dass bei einer null-UUID eine Exception geworfen wird.
     */
    @Test
    void assignAsset_nullUuid() {
        BokerfiException ex = assertThrows(BokerfiException.class,
                () -> assetService.assignAsset(1L, (String) null));
        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    /**
     * Prüft, dass eine Exception geworfen wird, wenn der User zur UUID nicht
     * gefunden wird.
     */
    @Test
    void assignAsset_userNotFound() {
        when(userRepository.findByUuid(123L)).thenReturn(Optional.empty());

        BokerfiException ex = assertThrows(BokerfiException.class,
                () -> assetService.assignAsset(1L, "123"));
        assertEquals(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST, ex.getErrorCode());
    }

    // ---------- updateAsset ----------

    /**
     * Testet ein vollständiges Update aller Felder eines Assets.
     * Erwartet, dass alle Werte aus dem DTO übernommen werden.
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_fullUpdate() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setInventoryNumber("INV-1");

        AssetUpdate dto = new AssetUpdate(
                "INV-2",
                "Name",
                1L,
                2L,
                LocalDate.now(),
                LocalDate.now().plusDays(1),
                "NEW",
                "Model Y",
                "Description Z",
                "Section B",
                null);

        AssetType type = new AssetType();
        Location location = new Location();

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.existsByInventoryNumber("INV-2")).thenReturn(false);
        when(assetTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(locationRepository.findById(2L)).thenReturn(Optional.of(location));
        when(assetRepository.save(any())).thenReturn(asset);

        Asset result = assetService.updateAsset(1L, dto);

        assertEquals("INV-2", result.getInventoryNumber());
        assertEquals(type, result.getType());
        assertEquals(location, result.getLocation());
        assertEquals("Model Y", result.getModel());
        assertEquals("Description Z", result.getDescription());
        assertEquals("Section B", result.getSection());
    }

    /**
     * Testet ein partielles Update, bei dem nur einige Felder im DTO gesetzt sind.
     * Erwartet, dass nur die gesetzten Felder aktualisiert werden und der Rest
     * unverändert bleibt.
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_partialUpdate() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setInventoryNumber("INV-1");
        asset.setName("Old Name");

        AssetUpdate dto = new AssetUpdate(null, "New Name", null, null, null, null, null, null, null, null, null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.save(any())).thenReturn(asset);

        Asset result = assetService.updateAsset(1L, dto);

        assertEquals("INV-1", result.getInventoryNumber());
        assertEquals("New Name", result.getName());
    }

    /**
     * Prüft, dass eine Exception fliegt, wenn die neue Inventarnummer bereits
     * vergeben ist.
     */
    @Test
    void updateAsset_inventoryConflict() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setInventoryNumber("INV-1");

        AssetUpdate dto = new AssetUpdate("INV-X", null, null, null, null, null, null, null, null, null, null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.existsByInventoryNumber("INV-X")).thenReturn(true);

        BokerfiException ex = assertThrows(BokerfiException.class,
                () -> assetService.updateAsset(1L, dto));

        assertEquals(BokerfiErrorCode.ENTITY_ALREADY_EXISTS, ex.getErrorCode());
    }

    /**
     * Prüft, dass kein Konflikt gemeldet wird, wenn die Inventarnummer gleich
     * bleibt (Update auf sich selbst).
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_sameInventoryNumber() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setInventoryNumber("INV-1");

        AssetUpdate dto = new AssetUpdate("INV-1", null, null, null, null, null, null, null, null, null, null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.save(any())).thenReturn(asset);

        Asset result = assetService.updateAsset(1L, dto);

        assertEquals("INV-1", result.getInventoryNumber());
        // Implicitly verifies existsByInventoryNumber is not called or ignored
    }

    /**
     * Prüft Exception bei nicht existierendem Asset.
     */
    @Test
    void updateAsset_notFound() {
        when(assetRepository.findById(99L)).thenReturn(Optional.empty());
        AssetUpdate dto = new AssetUpdate(null, null, null, null, null, null, null, null, null, null, null);
        assertThrows(BokerfiException.class, () -> assetService.updateAsset(99L, dto));
    }

    /**
     * Prüft Exception, wenn der angegebene AssetType nicht existiert.
     */
    @Test
    void updateAsset_typeNotFound() {
        Asset asset = new Asset();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetTypeRepository.findById(1L)).thenReturn(Optional.empty());
        AssetUpdate dto = new AssetUpdate(null, null, 1L, null, null, null, null, null, null, null, null);
        assertThrows(BokerfiException.class, () -> assetService.updateAsset(1L, dto));
    }

    /**
     * Prüft Exception, wenn die angegebene Location nicht existiert.
     */
    @Test
    void updateAsset_locationNotFound() {
        Asset asset = new Asset();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(locationRepository.findById(1L)).thenReturn(Optional.empty());
        AssetUpdate dto = new AssetUpdate(null, null, null, 1L, null, null, null, null, null, null, null);
        assertThrows(BokerfiException.class, () -> assetService.updateAsset(1L, dto));
    }

    // ---------- reportDefect ----------

    /**
     * Testet das Melden eines Defekts.
     * Erwartet Statusübergang zu WAITING_FOR_REPAIR_RETURN und Update der
     * Condition.
     */
    @Test
    void reportDefect_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.reportDefect(1L, "Broken screen");

        assertEquals(AssetStatus.WAITING_FOR_REPAIR_RETURN, asset.getStatus());
        assertTrue(asset.getCondition().contains("Broken screen"));
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang beim Melden eines Defekts (z.B. wenn Asset IN_STOCK
     * ist).
     */
    @Test
    void reportDefect_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK); // Not ASSIGNED

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.reportDefect(1L, "Damage"));
    }

    // ---------- markAssetAsLost / confirmAssetLost ----------

    /**
     * Testet das Markieren eines Assets als verloren (vorläufig).
     */
    @Test
    void markAssetAsLost_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.markAssetAsLost(1L);

        assertEquals(AssetStatus.MARKED_LOST, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang beim Markieren als verloren.
     */
    @Test
    void markAssetAsLost_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.markAssetAsLost(1L));
    }

    /**
     * Testet die endgültige Bestätigung des Verlusts.
     * Erwartet Status LOST und Beendigung der aktiven Zuweisung.
     */
    @Test
    void confirmAssetLost_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.MARKED_LOST);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(true);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetAndActiveTrue(asset)).thenReturn(List.of(assignment));

        assetService.confirmAssetLost(1L);

        assertEquals(AssetStatus.LOST, asset.getStatus());
        assertNull(asset.getAssignee());
        assertFalse(assignment.isActive());
        assertNotNull(assignment.getReturnedAt());
        verify(assetRepository).save(asset);
        verify(assignmentRepository).save(assignment);
    }

    /**
     * Prüft illegalen Übergang bei Verlustbestätigung.
     */
    @Test
    void confirmAssetLost_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.confirmAssetLost(1L));
    }

    // ---------- Repair Workflow ----------

    /**
     * Testet das Markieren für Reparatur-Rückgabe.
     */
    @Test
    void markAssetForRepairReturn_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.markAssetForRepairReturn(1L);

        assertEquals(AssetStatus.WAITING_FOR_REPAIR_RETURN, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang bei Markierung für Reparatur-Rückgabe.
     */
    @Test
    void markAssetForRepairReturn_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.markAssetForRepairReturn(1L));
    }

    /**
     * Testet die Bestätigung der Rückgabe eines defekten Assets.
     * Erwartet Status RETURNED_REPAIR und Beendigung der Zuweisung.
     */
    @Test
    void confirmAssetRepairReturn_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.WAITING_FOR_REPAIR_RETURN);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(true);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetAndActiveTrue(asset)).thenReturn(List.of(assignment));

        assetService.confirmAssetRepairReturn(1L);

        assertEquals(AssetStatus.RETURNED_REPAIR, asset.getStatus());
        assertFalse(assignment.isActive());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang bei Bestätigung der Reparatur-Rückgabe.
     */
    @Test
    void confirmAssetRepairReturn_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.confirmAssetRepairReturn(1L));
    }

    /**
     * Testet den Beginn der Reparatur-Wartung.
     * Erwartet Statusübergang zu MAINTENANCE_REPAIR.
     */
    @Test
    void beginRepairMaintenance_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.RETURNED_REPAIR);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.beginRepairMaintenance(1L);

        assertEquals(AssetStatus.MAINTENANCE_REPAIR, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang beim Start der Reparatur-Wartung.
     */
    @Test
    void beginRepairMaintenance_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.beginRepairMaintenance(1L));
    }

    /**
     * Testet den Abschluss einer Reparatur.
     * Erwartet Rückkehr zum Status READY_FOR_REPAIR_PICKUP und Benachrichtigung des
     * ursprünglichen Nutzers.
     */
    @Test
    void finishRepair_fromRepair() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.MAINTENANCE_REPAIR);
        User user = new User();
        asset.setAssignee(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.finishRepair(1L);

        assertEquals(AssetStatus.READY_FOR_REPAIR_PICKUP, asset.getStatus());
        assertEquals(user, asset.getAssignee()); // Assignee kept
        verify(notificationService).sendAvailabilityNotification(user, asset);
        verify(assetRepository).save(asset);
    }

    /**
     * Testet den Abschluss einer geplanten Wartung.
     * Erwartet Rückkehr in den Bestand (IN_STOCK), da kein Nutzer zugeordnet ist.
     */
    @Test
    void finishRepair_fromScheduled() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.MAINTENANCE_FINAL); // "Scheduled" flag implied by context in service code comments

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.finishRepair(1L);

        assertEquals(AssetStatus.IN_STOCK, asset.getStatus());
        assertNull(asset.getAssignee());
    }

    /**
     * Prüft illegalen Zustand beim Abschluss einer Wartung (z.B. wenn Asset gar
     * nicht in Wartung ist).
     */
    @Test
    void finishRepair_illegalTransport() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.finishRepair(1L));
    }

    // ---------- Scheduled Maintenance ----------

    /**
     * Testet den Beginn einer geplanten Wartung.
     * Erwartet Statusübergang zu MAINTENANCE_FINAL (impliziert scheduled).
     */
    @Test
    void beginScheduledMaintenance_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.beginScheduledMaintenance(1L);

        assertEquals(AssetStatus.MAINTENANCE_FINAL, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang bei geplanter Wartung.
     */
    @Test
    void beginScheduledMaintenance_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.beginScheduledMaintenance(1L));
    }

    // ---------- Final Return Workflow ----------

    /**
     * Testet das Markieren zur endgültigen Rückgabe.
     */
    @Test
    void markAssetForFinalReturn_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.markAssetForFinalReturn(1L);

        assertEquals(AssetStatus.WAITING_FOR_FINAL_RETURN, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang beim Markieren zur endgültigen Rückgabe.
     */
    @Test
    void markAssetForFinalReturn_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.markAssetForFinalReturn(1L));
    }

    /**
     * Testet die Bestätigung der endgültigen Rückgabe.
     * Erwartet Status RETURNED_FINAL.
     */
    @Test
    void confirmAssetFinalReturn_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.WAITING_FOR_FINAL_RETURN);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(true);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetAndActiveTrue(asset)).thenReturn(List.of(assignment));

        assetService.confirmAssetFinalReturn(1L);

        assertEquals(AssetStatus.RETURNED_FINAL, asset.getStatus());
        assertNull(asset.getAssignee());
        assertFalse(assignment.isActive());
        verify(assetRepository).save(asset);
        verify(assignmentRepository).save(assignment);
    }

    /**
     * Prüft illegalen Übergang bei Bestätigung der endgültigen Rückgabe.
     */
    @Test
    void confirmAssetFinalReturn_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.confirmAssetFinalReturn(1L));
    }

    /**
     * Testet den Beginn der Abschluss-Aufbereitung (Final Maintenance).
     */
    @Test
    void beginFinalMaintenance_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.RETURNED_FINAL);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.beginFinalMaintenance(1L);

        assertEquals(AssetStatus.MAINTENANCE_FINAL, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang bei Beginn der Abschluss-Aufbereitung.
     */
    @Test
    void beginFinalMaintenance_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.beginFinalMaintenance(1L));
    }

    // ---------- Restock / Return ----------

    /**
     * Testet das Zurücklagern (Restock) eines Assets nach der Wartung.
     * Erwartet Status IN_STOCK.
     */
    @Test
    void restock_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.MAINTENANCE_FINAL);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.restock(1L);

        assertEquals(AssetStatus.IN_STOCK, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Prüft illegalen Übergang beim Restock.
     */
    @Test
    void restock_illegalTransition() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.restock(1L));
    }

    /**
     * Testet die direkte Rückgabe eines Assets (z.B. reguläres Ende der Leihe).
     */
    @Test
    void returnAsset_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED);
        User user = new User();
        asset.setAssignee(user);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(true);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetAndActiveTrue(asset)).thenReturn(List.of(assignment));

        assetService.returnAsset(1L);

        assertEquals(AssetStatus.IN_STOCK, asset.getStatus());
        assertNull(asset.getAssignee());
        assertFalse(assignment.isActive());
        verify(assetRepository).save(asset);
    }

    // ---------- Retire ----------

    /**
     * Testet das Ausmustern (Retire) eines Assets.
     */
    @Test
    void retireAsset_success() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.retireAsset(1L);

        assertEquals(AssetStatus.RETIRED, asset.getStatus());
        verify(assetRepository).save(asset);
    }

    /**
     * Testet das Ausmustern direkt aus der Wartung.
     */
    @Test
    void retireAsset_fromMaintenance() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.MAINTENANCE_REPAIR);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(true);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetAndActiveTrue(asset)).thenReturn(List.of(assignment));

        assetService.retireAsset(1L);

        assertFalse(assignment.isActive());
        assertEquals(AssetStatus.RETIRED, asset.getStatus());
    }

    /**
     * Prüft illegalen Übergang (bereits Retired).
     */
    @Test
    void retireAsset_illegalInput() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.RETIRED); // Already retired

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.retireAsset(1L));
    }

    // ---------- Queries ----------

    /**
     * Testet die Suche nach Assets eines Assignees.
     */
    @Test
    void findByAssigneeId() {
        assetService.findByAssigneeId(10L);
        verify(assetRepository).findByAssignee_Id(10L);
    }

    /**
     * Testet die Suche nach Usern per Email (Erfolg).
     */
    @Test
    void getUserByEmail_found() {
        User user = new User();
        when(userRepository.findByEmailIgnoreCase("test@test.de")).thenReturn(Optional.of(user));
        assertEquals(user, assetService.getUserByEmail("test@test.de"));
    }

    /**
     * Testet die Suche nach Usern per Email (Nicht gefunden).
     */
    @Test
    void getUserByEmail_notFound() {
        when(userRepository.findByEmailIgnoreCase("test@test.de")).thenReturn(Optional.empty());
        assertThrows(BokerfiException.class, () -> assetService.getUserByEmail("test@test.de"));
    }

    /**
     * Testet das Abrufen der Zuweisungshistorie.
     */
    @Test
    void getAssignmentHistory_success() {
        Asset asset = new Asset();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        assetService.getAssignmentHistory(1L);
        verify(assignmentRepository).findByAssetOrderByStartsAtDesc(asset);
    }

    /**
     * Testet das Abrufen eines Assets per ID.
     */
    @Test
    void getAsset_success() {
        Asset asset = new Asset();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        assertEquals(asset, assetService.getAsset(1L));
    }

    /**
     * Testet Exception beim Abrufen eines nicht existierenden Assets.
     */
    @Test
    void getAsset_notFound() {
        when(assetRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BokerfiException.class, () -> assetService.getAsset(1L));
    }

    // ---------- createAsset ----------

    /**
     * Testet die erfolgreiche Erstellung eines neuen Assets.
     */
    @Test
    @SuppressWarnings("null")
    void createAsset_success() {
        de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate dto = new de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate(
                "INV-NEW", "New Asset", 1L, 2L, LocalDate.now(), LocalDate.now().plusYears(2),
                "NEW", "Model X", "Desc", "Section A");

        AssetType type = new AssetType();
        Location location = new Location();

        when(assetRepository.existsByInventoryNumber("INV-NEW")).thenReturn(false);
        when(assetTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(locationRepository.findById(2L)).thenReturn(Optional.of(location));
        when(assetRepository.save(any(Asset.class))).thenAnswer(i -> i.getArguments()[0]);

        Asset created = assetService.createAsset(dto);

        assertNotNull(created);
        assertEquals("INV-NEW", created.getInventoryNumber());
        assertEquals("New Asset", created.getName());
        assertEquals(type, created.getType());
        assertEquals(location, created.getLocation());
    }

    /**
     * Prüft Exception bei doppelter Inventarnummer.
     */
    @Test
    void createAsset_duplicateInventory() {
        de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate dto = new de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate(
                "INV-DUP", "New Asset", 1L, null, null, null, null, null, null, null);

        when(assetRepository.existsByInventoryNumber("INV-DUP")).thenReturn(true);

        assertThrows(BokerfiException.class, () -> assetService.createAsset(dto));
    }

    /**
     * Prüft Exception bei nicht existierendem AssetType.
     */
    @Test
    void createAsset_typeNotFound() {
        de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate dto = new de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate(
                "INV-NEW", "New Asset", 99L, null, null, null, null, null, null, null);

        when(assetRepository.existsByInventoryNumber("INV-NEW")).thenReturn(false);
        when(assetTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BokerfiException.class, () -> assetService.createAsset(dto));
    }

    /**
     * Prüft Exception bei nicht existierender Location.
     */
    @Test
    void createAsset_locationNotFound() {
        de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate dto = new de.uni_bremen.cs.swp.bokerfi.dto.AssetCreate(
                "INV-NEW", "New Asset", 1L, 99L, null, null, null, null, null, null);

        AssetType type = new AssetType();

        when(assetRepository.existsByInventoryNumber("INV-NEW")).thenReturn(false);
        when(assetTypeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(locationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BokerfiException.class, () -> assetService.createAsset(dto));
    }

    // ---------- Additional Coverage Tests ----------

    /**
     * Testet Neuzuweisung mittels User-ID.
     */
    @Test
    @SuppressWarnings("null")
    void assignAsset_reassign() {
        User user = new User();
        user.setId(20L);

        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(20L)).thenReturn(Optional.of(user));

        assetService.assignAsset(1L, 20L); // Uses overload (Long, Long)

        assertEquals(user, asset.getAssignee());
        verify(assignmentRepository).save(any(AssetAssignment.class));
    }

    /**
     * Prüft Zuweisung bei illegalem Status.
     */
    @Test
    void assignAsset_illegalStatus() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.ASSIGNED); // Not IN_STOCK or READY_FOR_INITIAL_PICKUP

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assertThrows(BokerfiException.class, () -> assetService.assignAsset(1L, 10L));
    }

    /**
     * Prüft verschiedene Overloads der assignAsset-Methode.
     */
    @Test
    @SuppressWarnings("null")
    void assignAsset_overloads() {
        User user = new User();
        user.setId(10L);
        user.setUuid(123L);
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.findByUuid(123L)).thenReturn(Optional.of(user));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        // Test overload (Long, Long, date)
        assetService.assignAsset(1L, 10L, LocalDateTime.now().plusDays(5));

        // Test overload (Long, String, date)
        assetService.assignAsset(1L, "123", LocalDateTime.now().plusDays(5));

        verify(assignmentRepository, times(2)).save(any(AssetAssignment.class));
    }

    /**
     * Prüft Exception-Handling bei DB-Fehlern während der Zuweisung.
     */
    @Test
    @SuppressWarnings("null")
    void assignAsset_exceptionHandling() {
        User user = new User();
        user.setId(10L);
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        // Force exception during save
        when(assignmentRepository.save(any())).thenThrow(new RuntimeException("DB Error"));

        assertThrows(RuntimeException.class, () -> assetService.assignAsset(1L, 10L));
    }

    /**
     * Testet automatische Erstellung einer Assignment-Entity beim Handover,
     * wenn keine passende vorbereitete gefunden wird (Auto-Assignment).
     */
    @Test
    @SuppressWarnings("null")
    void confirmHandover_autoCreateAssignment() {
        User user = new User();
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        asset.setAssignee(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        // No pending assignments found
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(Collections.emptyList());

        assetService.confirmHandover(1L);

        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
        verify(assignmentRepository).save(any(AssetAssignment.class)); // Should auto-create
    }

    /**
     * Testet Legacy-Pfad: Eine aktive Assignment-Entity existiert bereits und passt
     * zum User.
     */
    @Test
    void confirmHandover_legacyActive() {
        User user = new User();
        user.setId(99L);
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
        asset.setAssignee(user);

        AssetAssignment activeAss = new AssetAssignment();
        activeAss.setActive(true);
        activeAss.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        // No inactive pending, but one active exists
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(activeAss));

        assetService.confirmHandover(1L);

        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
    }

    /**
     * Prüft, ob ein Status-Override im Update-DTO übernommen wird.
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_statusOverride() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        // DTO with status override
        AssetUpdate dto = new AssetUpdate(null, null, null, null, null, null, "LOST", null, null, null,
                AssetStatus.LOST);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.save(any())).thenReturn(asset);

        assetService.updateAsset(1L, dto);

        assertEquals(AssetStatus.LOST, asset.getStatus());
    }

    /**
     * Testet Zuweisung mit explizitem Startzeitpunkt.
     */
    @Test
    @SuppressWarnings("null")
    void assignAsset_withStartTime() {
        User user = new User();
        user.setId(30L);
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(30L)).thenReturn(Optional.of(user));

        assetService.assignAsset(1L, 30L, start, null);

        verify(assignmentRepository).save(argThat(a -> a.getStartsAt().equals(start)));
    }

    /**
     * Prüft Exception im Legacy-Pfad, wenn das existierende aktive Assignment
     * einem anderen User gehört.
     */
    @Test
    void confirmHandover_legacyFail() {
        User user = new User();
        user.setId(50L);
        User otherUser = new User();
        otherUser.setId(51L);

        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
        asset.setAssignee(user);

        // Active assignment exists but for OTHER user
        AssetAssignment activeAss = new AssetAssignment();
        activeAss.setActive(true);
        activeAss.setUser(otherUser);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(activeAss));

        assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));
    }

    /**
     * Testet erfolgreichen Legacy-Pfad, wenn User übereinstimmt.
     */
    @Test
    void confirmHandover_legacySuccess() {
        User user = new User();
        user.setId(50L);

        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);
        asset.setAssignee(user);

        // Active assignment exists AND matches user (Legacy recovery path)
        AssetAssignment activeAss = new AssetAssignment();
        activeAss.setActive(true);
        activeAss.setUser(user);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(activeAss));

        assetService.confirmHandover(1L);

        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
        assertTrue(activeAss.isActive());
    }

    /**
     * Prüft, dass eine Exception fliegt wenn der User bei Zuweisung per ID nicht
     * gefunden wird.
     */
    @Test
    void assignAsset_userNotFound_long() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.IN_STOCK);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BokerfiException.class, () -> assetService.assignAsset(1L, 99L));
    }

    /**
     * Testet Update eines Assets ohne Änderungen (alle DTO Felder null).
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_noChange() {
        Asset asset = new Asset();
        asset.setId(1L);
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.save(any())).thenReturn(asset);

        // All nulls
        AssetUpdate dto = new AssetUpdate(null, null, null, null, null, null, null, null, null, null, null);
        assetService.updateAsset(1L, dto);

        verify(assetRepository).save(asset);
    }

    /**
     * Prüft Zuweisung eines Assets, das bereits READY_FOR_INITIAL_PICKUP ist.
     * Erwartet, dass Status unverändert bleibt.
     */
    @Test
    void assignAsset_readyForPickup() {
        User user = new User();
        user.setId(10L);
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_INITIAL_PICKUP);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));

        assetService.assignAsset(1L, 10L);

        assertEquals(AssetStatus.READY_FOR_INITIAL_PICKUP, asset.getStatus());
    }

    /**
     * Testet Handover bei Reparatur-Abholung, wenn bereits eine Assignment-Entity
     * vorhanden ist
     * (Standardfall Reparaturprozess).
     */
    @Test
    void confirmHandover_repairPickup_withAssignment() {
        User user = new User();
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        asset.setAssignee(user);

        AssetAssignment assignment = new AssetAssignment();
        assignment.setActive(false);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(List.of(assignment));

        assetService.confirmHandover(1L);

        assertTrue(assignment.isActive());
        assertEquals(AssetStatus.ASSIGNED, asset.getStatus());
    }

    /**
     * Testet Update, wenn Inventarnummer im Asset null ist (sollte nicht vorkommen,
     * aber Logik muss stabil sein).
     */
    @Test
    @SuppressWarnings("null")
    void updateAsset_inventoryNull() {
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setInventoryNumber("OLD");
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assetRepository.save(any())).thenReturn(asset);

        AssetUpdate dto = new AssetUpdate(null, "New Name", null, null, null, null, null, null, null, null, null);
        assetService.updateAsset(1L, dto);

        assertEquals("OLD", asset.getInventoryNumber());
        assertEquals("New Name", asset.getName());
    }

    /**
     * Prüft Exception, wenn Asset bei Zuweisung nicht gefunden wird.
     */
    @Test
    void assignAsset_assetNotFound() {
        when(assetRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BokerfiException.class, () -> assetService.assignAsset(99L, 1L, null, null));
    }

    /**
     * Testet, dass eine Exception fliegt wenn ein Asset zur Reparatur abgeholt
     * werden soll,
     * aber kein Assignee gesetzt ist und auch kein Fallback greift.
     */
    @Test
    void confirmHandover_repair_noAssignee() {
        // Status is READY_FOR_REPAIR_PICKUP but assignee is null
        // Should go to fallback "Search active assignment"
        Asset asset = new Asset();
        asset.setId(1L);
        asset.setStatus(AssetStatus.READY_FOR_REPAIR_PICKUP);
        asset.setAssignee(null);

        // Fail fallback to prove we reached it
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(assignmentRepository.findByAssetOrderByStartsAtDesc(asset)).thenReturn(Collections.emptyList());

        assertThrows(BokerfiException.class, () -> assetService.confirmHandover(1L));
    }

    /**
     * Testet das Abrufen aller aktiven Zuweisungen eines Users.
     */
    @Test
    void getActiveAssignments_success() {
        Long userId = 10L;
        AssetAssignment assignment = new AssetAssignment();
        when(assignmentRepository.findActiveByUserId(userId)).thenReturn(List.of(assignment));

        List<AssetAssignment> result = assetService.getActiveAssignments(userId);

        assertEquals(1, result.size());
        assertEquals(assignment, result.get(0));
        verify(assignmentRepository).findActiveByUserId(userId);
    }
}
