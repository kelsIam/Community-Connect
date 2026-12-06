package com.communityconnect.backend.exception;

//centralize how our API handles errors instead of requiring every controller to handle them individually

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

//makes this handler available across controllers
@RestControllerAdvice
public class GlobalExceptionHandler {
    //MethodArgumentNotValidException catches validation failures from @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException exception){
        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    //IllegalArgumentException catches errors such as a user ID that doesn't exist
    //shouldn't always mean 404 not found -- this is a simple starting point
    //need to add more specific exception types as API grows
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException exception){
        Map<String, String> error = new HashMap<>();
        error.put("error", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    //deleting an org that still has memberships or invitations can violate database foreign-key constraints
    //want API to return 409 Conflict isntead of an unhelpful server error
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(DataIntegrityViolationException exception){
        Map<String, String> error = new HashMap<>();

        error.put("error", "This operation conflicts with existing records or database constraints.");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatusException(
            ResponseStatusException exception) {

        Map<String, String> error = new HashMap<>();
        error.put("error", exception.getReason());

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(error);
    }
}
