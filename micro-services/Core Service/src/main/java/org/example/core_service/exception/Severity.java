package org.example.core_service.exception;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : Severity
 */

public enum Severity {
    INFO,        // Informational, no action needed
    WARNING,     // Something unexpected, but not fatal
    ERROR,       // Recoverable error, needs attention
    CRITICAL     // System failure or data loss risk
}

