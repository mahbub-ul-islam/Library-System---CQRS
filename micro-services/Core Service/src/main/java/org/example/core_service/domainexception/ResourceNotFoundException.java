package org.example.core_service.domainexception;

import org.example.core_service.exception.DomainException;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;

import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : EntityNotFoundException
 */

public class ResourceNotFoundException extends DomainException {
    public ResourceNotFoundException(String entityType, String identifierKey, String identifierValue) {
        super(entityType + " not found",
                ErrorDto.of(
                        entityType.toUpperCase() + "_NOT_FOUND",
                        "No " + entityType.toLowerCase() + " exists with the specified " + identifierKey,
                        Map.of(identifierKey, identifierValue),
                        404,
                        Severity.CRITICAL
                ));
    }
}

