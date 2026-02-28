package de.uni_bremen.cs.swp.bokerfi.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Globaler Exception-Handler (Advice) für die Anwendung.
 * Fängt Exceptions ab und mappt sie auf passende HTTP-Statuscodes.
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Behandelt Datenbank-Konflikte (z.B. Unique Constraint Verletzung).
     *
     * @param ex Die Exception.
     * @return 409 Conflict.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Void> handleConflict(DataIntegrityViolationException ex) {
        log.warn("Handling DataIntegrityViolationException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    /**
     * Behandelt anwendungsspezifische Exceptions.
     *
     * @param ex Die BokerfiException.
     * @return Passender HTTP-Status je nach Error Code.
     */
    @ExceptionHandler(BokerfiException.class)
    public ResponseEntity<String> handleBokerfi(BokerfiException ex) {
        HttpStatus status = switch (ex.getErrorCode()) {
            case ENTITY_DOES_NOT_EXIST -> HttpStatus.NOT_FOUND;
            case ENTITY_ALREADY_EXISTS, EMAIL_ALREADY_EXISTS, ILLEGAL_TRANSITION, CONFLICT -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        log.warn("Handling BokerfiException: {}, Mapped Status: {}", ex.getErrorCode(), status);
        return ResponseEntity.status(status).body(ex.getErrorCode().name());
    }

    /**
     * Behandelt Validierungsfehler (z.B. @NotNull).
     *
     * @param ex Die Exception.
     * @return 400 Bad Request.
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Void> handleAll(Exception ex) throws Exception {
        if (ex instanceof org.springframework.security.access.AccessDeniedException ||
                ex instanceof org.springframework.security.core.AuthenticationException) {
            throw ex;
        }
        log.error("Unhandled exception caught: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}
