package org.example.lending_service.query.enums;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderStatus
 */

public enum OrderStatus {
    CREATED,            // Order initiated, Saga starts
    BOOK_RESERVED,      // Book instance successfully reserved
    MEMBERSHIP_CONFIRMED,    // Patron eligibility confirmed
    BOOK_BORROWED,      // Book officially marked as borrowed
    COMPLETED,          // Lending finalized successfully
    REJECTED,           // Saga failed (e.g. ineligible, unavailable)
    CANCELLED           // Explicit cancellation or compensation triggered
}

