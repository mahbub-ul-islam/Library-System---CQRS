package org.example.membership_service.query.enums;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronStatus
 */

public enum PatronStatus {
    ELIGIBLE,         // Patron can borrow books
    BORROWED, // Patron has an active borrowed book
    SUSPENDED,        // Temporarily restricted from borrowing
    EXPIRED           // Membership expired, renewal required
}
