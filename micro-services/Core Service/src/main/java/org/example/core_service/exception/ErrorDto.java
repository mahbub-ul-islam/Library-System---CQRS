package org.example.core_service.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : ErrorDto
 */

@Getter
@Builder
@AllArgsConstructor
public class ErrorDto {
    private final String code;                     // Machine-readable error code
    private final String message;                  // Human-readable message
    private final Map<String, Object> metadata;    // Contextual data (e.g. IDs, fields)
    private final Instant timestamp;               // When the error occurred
    private final int status;                      // HTTP status code (e.g. 404, 400)
    private final Severity severity;               // Error severity level

    public static ErrorDto of(String code, String message, Map<String, Object> metadata,
                              int status, Severity severity) {
        return ErrorDto.builder()
                .code(code)
                .message(message)
                .metadata(metadata)
                .timestamp(Instant.now())
                .status(status)
                .severity(severity)
                .build();
    }
}

