package com.example.ciuban_babatinca_pos.presentation.api;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;

import java.nio.file.AccessDeniedException;

@ControllerAdvice
public class GlobalControllerAdvice {


    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<String> handleBadRequest(Exception ex, WebRequest request) {
        return new ResponseEntity<>("Ungültige Anfrage: " + ex.getMessage(), HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<String> handleUnauthorized(Exception ex, WebRequest request) {
        return new ResponseEntity<>("Nicht autorisiert: " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }


    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<String> handleForbidden(Exception ex, WebRequest request) {
        return new ResponseEntity<>("Zugriff verweigert: " + ex.getMessage(), HttpStatus.FORBIDDEN);
    }



    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<String> handleAll(Exception ex, WebRequest request) {
        return new ResponseEntity<>("Interner Serverfehler: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<String> handleEntityNotFoundException(EntityNotFoundException ex) {
        return new ResponseEntity<>("Entity nicht gefunden: " + ex.getMessage(), HttpStatus.NOT_FOUND);
    }



}
