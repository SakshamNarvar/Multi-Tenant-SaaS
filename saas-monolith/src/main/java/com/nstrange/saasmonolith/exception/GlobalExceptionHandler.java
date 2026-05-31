package com.nstrange.saasmonolith.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        String message = "A database conflict occurred.";

        if (ex.getCause() != null && ex.getCause().getCause() != null) {
            String dbMessage = ex.getCause().getCause().getMessage();
            if (dbMessage != null && dbMessage.contains("duplicate key value violates unique constraint")) {
                message = "The provided data must be unique, but a duplicate was found.";
            } else if (dbMessage != null) {
                message = dbMessage;
            }
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
            "error", "Conflict",
            "message", message
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of(
            "error", "Bad Request",
            "message", ex.getMessage()
        ));
    }
}
