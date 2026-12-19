package com.profilecard.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(String message, Map<String, String> errors) { }
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> api(ApiException e) { return ResponseEntity.status(e.getStatus()).body(new ErrorResponse(e.getMessage(), null)); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErrorResponse("Please correct the highlighted fields.", errors));
    }
    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<ErrorResponse> credentials() { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Email or password is incorrect.", null)); }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> mismatch() { return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request parameter.", null)); }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> malformed() { return ResponseEntity.badRequest().body(new ErrorResponse("Request body is missing or malformed.", null)); }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> conflict() { return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("This change conflicts with existing account data.", null)); }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> unexpected() { return ResponseEntity.internalServerError().body(new ErrorResponse("Something went wrong. Please try again.", null)); }
}
