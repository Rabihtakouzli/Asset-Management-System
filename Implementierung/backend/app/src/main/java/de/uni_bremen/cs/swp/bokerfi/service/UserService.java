package de.uni_bremen.cs.swp.bokerfi.service;

import de.uni_bremen.cs.swp.bokerfi.dto.UserCreate;
import de.uni_bremen.cs.swp.bokerfi.dto.UserUpdate;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode;
import de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException;
import de.uni_bremen.cs.swp.bokerfi.persistence.UserRepository;
import de.uni_bremen.cs.swp.bokerfi.model.User;
import de.uni_bremen.cs.swp.bokerfi.model.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service zur Verwaltung von Benutzern.
 * Zuständig für CRUD-Operationen und Aktivierung/Deaktivierung.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Ruft alle Benutzer ab.
     *
     * @return Liste aller Benutzer.
     */
    public List<User> findAll() {
        return repository.findAll();
    }

    /**
     * Sucht einen Benutzer nach ID.
     *
     * @param id Die Benutzer-ID.
     * @return Optional mit Benutzer, falls gefunden.
     */
    public Optional<User> findById(Long id) {
        return repository.findById(java.util.Objects.requireNonNull(id));
    }

    /**
     * Erstellt einen neuen Benutzer.
     * Überprüft auf Duplikate bei E-Mail und Personalnummer.
     *
     * @param dto Die Benutzerdaten.
     * @return Der erstellte Benutzer.
     */
    public User create(UserCreate dto) {
        log.info("Creating user with email: {}", dto.email());

        // Explicit duplicate check
        if (repository.existsByEmail(dto.email()))

        {
            log.warn("User creation failed: Email '{}' already exists", dto.email());
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }

        if (dto.personnelNumber() != null && repository.existsByPersonnelNumber(dto.personnelNumber())) {
            log.warn("User creation failed: PersonnelNumber '{}' already exists", dto.personnelNumber());
            throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
        }

        User user = new User();
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());
        user.setPersonnelNumber(dto.personnelNumber());
        user.setRole(dto.role() != null ? dto.role() : UserRole.EMPLOYEE);
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setActive(true);
        user.setBirthDate(dto.birthDate());

        try {
            return repository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation during user creation: {}", e.getMessage());
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    /**
     * Aktualisiert einen bestehenden Benutzer.
     *
     * @param id  Die ID des Benutzers.
     * @param dto Die zu ändernden Daten.
     * @return Der aktualisierte Benutzer.
     */
    public User update(Long id, UserUpdate dto) {
        User user = repository.findById(java.util.Objects.requireNonNull(id))
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        if (dto.firstName() != null)
            user.setFirstName(dto.firstName());
        if (dto.lastName() != null)
            user.setLastName(dto.lastName());

        if (dto.email() != null && !dto.email().equalsIgnoreCase(user.getEmail())) {
            log.info("Updating email from '{}' to '{}' for user {}", user.getEmail(), dto.email(), id);
            // Debug: List all emails in DB to see why findByEmail misses
            repository.findAll().forEach(u -> log.info("DB User: ID={}, Email='{}'", u.getId(), u.getEmail()));

            repository.findByEmailIgnoreCase(dto.email()).ifPresent(existing -> {
                log.info("Found existing user with email '{}': ID={}", existing.getEmail(), existing.getId());
                if (!existing.getId().equals(user.getId())) {
                    log.warn("User update failed: Email '{}' already taken by user {}", dto.email(), existing.getId());
                    throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
                }
            });
            user.setEmail(dto.email());
        }

        if (dto.personnelNumber() != null && !dto.personnelNumber().equals(user.getPersonnelNumber())) {
            repository.findByPersonnelNumber(dto.personnelNumber()).ifPresent(existing -> {
                if (!existing.getId().equals(user.getId())) {
                    log.warn("User update failed: PN '{}' already taken by user {}", dto.personnelNumber(),
                            existing.getId());
                    throw new BokerfiException(BokerfiErrorCode.ENTITY_ALREADY_EXISTS);
                }
            });
            user.setPersonnelNumber(dto.personnelNumber());
        }

        if (dto.role() != null)
            user.setRole(dto.role());
        if (dto.active() != null)
            user.setActive(dto.active());

        if (dto.birthDate() != null)
            user.setBirthDate(dto.birthDate());

        try {
            return repository.saveAndFlush(java.util.Objects.requireNonNull(user));
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation during user update: {}", e.getMessage());
            throw new BokerfiException(BokerfiErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    /**
     * Löscht einen Benutzer.
     *
     * @param id Die ID des Benutzers.
     */
    public void delete(Long id) {
        if (!repository.existsById(java.util.Objects.requireNonNull(id))) {
            throw new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST);
        }
        repository.deleteById(id);
    }

    /**
     * Aktiviert einen Benutzer.
     *
     * @param id Die Benutzer-ID.
     */
    public void activate(Long id) {
        User user = repository.findById(java.util.Objects.requireNonNull(id))
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        user.setActive(true);
        repository.save(user); // Flush optional here but safer usually
    }

    /**
     * Deaktiviert einen Benutzer.
     *
     * @param id Die Benutzer-ID.
     */
    public void deactivate(Long id) {
        User user = repository.findById(java.util.Objects.requireNonNull(id))
                .orElseThrow(() -> new BokerfiException(BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        user.setActive(false);
        repository.save(user);
    }
}
