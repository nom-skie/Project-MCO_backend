package com.ws101.E_Proseso.Project.MCO.exception;

import com.ws101.E_Proseso.Project.MCO.config.GlobalExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom runtime exception thrown when a requested database entity cannot be found.
 * Spring Boot maps this to a clean HTTP 404 Not Found response via
 * {@link GlobalExceptionHandler#handleNotFound(RuntimeException)}.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with a descriptive message.
     *
     * @param message a human-readable description of the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
