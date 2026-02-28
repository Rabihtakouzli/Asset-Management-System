package de.uni_bremen.cs.swp.bokerfi.controller;

import de.uni_bremen.cs.swp.bokerfi.dto.HealthStatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Ein einfacher Controller, um den Status des Backends zu prüfen.
 */
@RestController
public class HealthController {

    /**
     * Gibt den aktuellen Status der Anwendung zurück.
     *
     * @return Eine Antwort, die "UP" enthält, wenn das Backend läuft.
     */
    @GetMapping("/health")
    public ResponseEntity<HealthStatusResponse> health() {
        return ResponseEntity.ok(new HealthStatusResponse("UP", Map.of("backend", "RUNNING")));
    }
}
