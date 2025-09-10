package org.example.membership_service.exception;

import org.example.core_service.exception.DomainException;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;

import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : DuplicateEmailException
 */

public class DuplicateEmailException extends DomainException {
    public DuplicateEmailException(String email) {
        super("Email conflict: patron already exists",
                ErrorDto.of(
                        "EMAIL_CONFLICT",
                        "A patron with this email already exists",
                        Map.of("email", email),
                        409,
                        Severity.ERROR
                )
        );
    }
}

