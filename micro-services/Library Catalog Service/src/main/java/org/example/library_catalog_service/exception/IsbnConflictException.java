package org.example.library_catalog_service.exception;

import org.example.core_service.exception.DomainException;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;

import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : IsbnConflictException
 */

public class IsbnConflictException extends DomainException {
    public IsbnConflictException(String isbn, String existingTitle, String existingAuthor) {
        super("ISBN conflict: inconsistent metadata",
                ErrorDto.of(
                        "ISBN_CONFLICT",
                        "ISBN already exists with different title or author",
                        Map.of(
                                "isbn", isbn,
                                "existingTitle", existingTitle,
                                "existingAuthor", existingAuthor
                        ),
                        409,
                        Severity.ERROR
                ));
    }
}

