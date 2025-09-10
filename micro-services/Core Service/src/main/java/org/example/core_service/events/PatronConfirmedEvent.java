package org.example.core_service.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Core Service
 * File        : PatronConfirmedEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class PatronConfirmedEvent {

    private final String orderId;
    private final String patronId;
    private final Boolean isEligible;
    private final String reason;
    private final String confirmedBy;
    private final LocalDateTime confirmedAt;
}

