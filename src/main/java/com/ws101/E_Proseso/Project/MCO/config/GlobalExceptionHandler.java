package com.ws101.E_Proseso.Project.MCO.config;

import com.ws101.E_Proseso.Project.MCO.exception.ResourceNotFoundException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Centralises error handling so every controller returns a uniform JSON error shape:
 * <pre>{ "error": "Human-readable message" }</pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Bean Validation failures triggered by {@code @Valid}.
     * Returns a structured field → message map.
     *
     * @param ex the validation exception raised by Spring's binding layer
     * @return 400 Bad Request with a map of field names to error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * Handles business rule violations such as a double-booked slot,
     * an incorrect password, or a mutation attempt on a free-document payment.
     *
     * @param ex the exception carrying the rule-violation message
     * @return 409 Conflict with an {@code error} body
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles bad input such as weekend date selection, invalid status strings,
     * or malformed request parameters.
     *
     * @param ex the exception carrying the validation message
     * @return 400 Bad Request with an {@code error} body
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadInput(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles residents attempting to access resources or administrative
     * endpoints they are not authorised to reach.
     *
     * @param ex the access-denied exception from Spring Security
     * @return 403 Forbidden with an {@code error} body
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles missing-entity lookups thrown by
     * {@link ResourceNotFoundException}, which extends {@code RuntimeException}.
     *
     * @param ex the runtime exception carrying the not-found message
     * @return 404 Not Found with an {@code error} body
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }
}
