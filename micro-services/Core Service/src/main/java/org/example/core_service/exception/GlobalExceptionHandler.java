package org.example.core_service.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : GlobalExceptionHandler
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorDto> handleDomainException(DomainException ex) {
        ErrorDto error = ex.getError();
        return ResponseEntity
                .status(error.getStatus())
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleGenericException(Exception ex) {
        ErrorDto fallback = ErrorDto.of(
                "INTERNAL_ERROR",
                "An unexpected error occurred",
                ExceptionUtils.single("exception", ex.getClass().getSimpleName()),
                500,
                Severity.CRITICAL
        );
        return ResponseEntity.status(500).body(fallback);
    }
}

