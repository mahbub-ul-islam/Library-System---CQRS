package org.example.library_catalog_service.exception;

import org.example.core_service.exception.DomainException;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;

import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : InvalidStateException
 */

public class InvalidStateException extends DomainException {
    public InvalidStateException(String entityType, String identifierKey, String identifierValue, String reason) {
        super(entityType + " is in an invalid state",
                ErrorDto.of(
                        entityType.toUpperCase() + "_INVALID_STATE",
                        reason,
                        Map.of(identifierKey, identifierValue),
                        409,
                        Severity.CRITICAL
                ));
    }
}

