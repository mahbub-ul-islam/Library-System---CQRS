package org.example.core_service.exception;

import lombok.Getter;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : DomainException
 */

@Getter
public abstract class DomainException extends RuntimeException {
    private final ErrorDto error;

    protected DomainException(String message, ErrorDto error) {
        super(message);
        this.error = error;
    }
}
