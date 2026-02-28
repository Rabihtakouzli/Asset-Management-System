package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.*;
import de.uni_bremen.cs.swp.bokerfi.model.User;
import de.uni_bremen.cs.swp.bokerfi.persistence.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller für die Authentifizierung von Benutzern.
 * Bietet Login-Funktionalität und Zugriff auf das eigene Profil.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthController.class);

    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final de.uni_bremen.cs.swp.bokerfi.security.TokenProvider tokenProvider;

    public AuthController(UserRepository userRepository,
            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
            de.uni_bremen.cs.swp.bokerfi.security.TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Meldet einen Benutzer an.
     *
     * @param credentials Die Login-Daten (Email und Passwort).
     * @return Eine Antwort mit dem JWT-Token und Benutzerdetails.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest credentials) {
        log.info("Login attempt for email: '{}'", credentials.email());
        if (credentials.email() == null || credentials.password() == null) {
            log.error("Email or password is null in request!");
            return ResponseEntity.status(400).build();
        }

        String email = credentials.email();
        String password = credentials.password();

        Optional<User> userOptional = userRepository.findByEmailIgnoreCase(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            log.info("User found with ID: {}", user.getId());

            if (!user.isActive()) {
                log.warn("Login attempt for inactive user: {}", email);
                return ResponseEntity.status(403).body(new ErrorResponse(403, "user ist deaktiviert",
                        de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode.USER_DEACTIVATED.name()));
            }

            boolean matches = passwordEncoder.matches(password, user.getPassword());
            log.info("Password match result: {}", matches);
            if (matches) {
                String token = tokenProvider.createToken(user);
                return ResponseEntity.ok(new LoginResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getRole(),
                        List.of(user.getRole()),
                        token));
            } else {
                log.warn("Password mismatch for user: {}", email);
            }
        } else {
            log.warn("User not found for email: {}", email);
        }

        return ResponseEntity.status(401).build();
    }

    /**
     * Ruft die Daten des aktuell angemeldeten Benutzers ab.
     *
     * @return Die Daten des Benutzers.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException(
                        de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));
        return ResponseEntity.ok(new UserResponse(
                user.getId(),
                user.getUuid(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPersonnelNumber(),
                user.getRole(),
                java.util.List.of(user.getRole()),
                true,
                user.getBirthDate()));
    }

    /**
     * Ändert das Passwort des aktuell angemeldeten Benutzers.
     *
     * @param request Das neue Passwort.
     * @return Leere Antwort bei Erfolg, Bad Request bei ungültigem Passwort.
     */
    @PatchMapping("/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(@RequestBody PasswordChangeRequest request) {
        if (request.newPassword() == null || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().build();
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new de.uni_bremen.cs.swp.bokerfi.exception.BokerfiException(
                        de.uni_bremen.cs.swp.bokerfi.exception.BokerfiErrorCode.ENTITY_DOES_NOT_EXIST));

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }
}
