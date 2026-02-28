package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.*;
import de.uni_bremen.cs.swp.bokerfi.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * REST-Controller für die Verwaltung von Benutzern.
 * Nur für Administratoren zugänglich.
 */
@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final de.uni_bremen.cs.swp.bokerfi.service.UserService service;

    public UserController(de.uni_bremen.cs.swp.bokerfi.service.UserService service) {
        this.service = service;
    }

    /**
     * Gibt eine Liste aller registrierten Benutzer zurück.
     *
     * @return Liste der Benutzer als DTOs.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(service.findAll().stream()
                .map(this::mapToResponse)
                .toList());
    }

    /**
     * Dedicated listing endpoint for assignment purposes.
     * Allowed for managers so they can populate assignment dropdowns.
     */
    @GetMapping("/assignment-list")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<List<UserResponse>> listUsersForAssignment() {
        return ResponseEntity.ok(service.findAll().stream()
                .map(this::mapToResponse)
                .toList());
    }

    /**
     * Ruft einen einzelnen Benutzer anhand der ID ab.
     *
     * @param id Die Benutzer-ID.
     * @return Der Benutzer oder 404.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return service.findById(id)
                .map(u -> ResponseEntity.ok(mapToResponse(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Erstellt einen neuen Benutzer.
     *
     * @param dto Die Benutzerdaten.
     * @return Der erstellte Benutzer.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserCreate dto) {
        User user = service.create(dto);
        java.net.URI location = java.net.URI.create("/api/v1/users/" + user.getId());
        return ResponseEntity
                .created(java.util.Objects.requireNonNull(location))
                .body(mapToResponse(user));
    }

    /**
     * Alternativer Endpunkt zum Erstellen (Trailing Slash).
     *
     * @param dto Die Benutzerdaten.
     * @return Der erstellte Benutzer.
     */
    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUserWithSlash(@RequestBody UserCreate dto) {
        return createUser(dto);
    }

    /**
     * Aktualisiert einen Benutzer teilweise (PATCH).
     *
     * @param id  Die Benutzer-ID.
     * @param dto Die neuen Daten.
     * @return Der aktualisierte Benutzer.
     */
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUserPatch(@PathVariable Long id,
            @RequestBody UserUpdate dto) {
        return ResponseEntity.ok(mapToResponse(service.update(id, dto)));
    }

    /**
     * Aktualisiert einen Benutzer vollständig (PUT).
     *
     * @param id  Die Benutzer-ID.
     * @param dto Die neuen Daten.
     * @return Der aktualisierte Benutzer.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUserPut(@PathVariable Long id,
            @RequestBody UserUpdate dto) {
        return ResponseEntity.ok(mapToResponse(service.update(id, dto)));
    }

    /**
     * Löscht einen Benutzer.
     *
     * @param id Die ID des zu löschenden Benutzers.
     * @return Leere Antwort bei Erfolg.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Aktiviert einen deaktivierten Benutzer.
     *
     * @param id Die Benutzer-ID.
     * @return Leere Antwort.
     */
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activate(@PathVariable Long id) {
        service.activate(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deaktiviert einen Benutzer (Soft Delete oder Sperre).
     *
     * @param id Die Benutzer-ID.
     * @return Leere Antwort.
     */
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUuid(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPersonnelNumber(),
                user.getRole(),
                user.getRole() != null ? java.util.List.of(user.getRole()) : java.util.List.of(),
                user.isActive(),
                user.getBirthDate());
    }
}
