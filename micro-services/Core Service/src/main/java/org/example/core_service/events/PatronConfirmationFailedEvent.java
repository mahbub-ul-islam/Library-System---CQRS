package org.example.core_service.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Core Service
 * File        : PatronConfirmationFailedEvent
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class PatronConfirmationFailedEvent {

    private final String orderId;
    private final String patronId;
    private final String reason;
    private final String requestedBy;
}

