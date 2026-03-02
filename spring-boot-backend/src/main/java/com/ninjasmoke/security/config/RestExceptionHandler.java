package com.ninjasmoke.security.config;

import com.ninjasmoke.security.api.ApiError;
import com.ninjasmoke.security.user.UserProvisioningConflictException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(UserProvisioningConflictException.class)
    public ResponseEntity<ApiError> handleUserProvisioningConflict(
            UserProvisioningConflictException ex, HttpServletRequest request) {
        var status = HttpStatus.CONFLICT;

        var body =
                new ApiError(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        ex.getMessage(),
                        request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        var status = HttpStatus.CONFLICT;

        var body =
                new ApiError(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        "Request could not be completed due to a data conflict (e.g., duplicate unique value).",
                        request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        var status = HttpStatus.BAD_REQUEST;

        var body =
                new ApiError(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        ex.getMessage(),
                        request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }
}