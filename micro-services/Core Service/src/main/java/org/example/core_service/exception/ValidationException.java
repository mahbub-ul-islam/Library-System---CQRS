package org.example.core_service.exception;

import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : ValidationException
 */

public class ValidationException extends DomainException {

    public ValidationException(Map<String, Object> fieldErrors) {
        super("Validation failed",
                ErrorDto.of(
                        "VALIDATION_FAILED",
                        "One or more fields are invalid",
                        fieldErrors,
                        400,
                        Severity.WARNING
                ));
    }

    public ValidationException(String field, String message) {
        this(Map.of(field, message));
    }
}

