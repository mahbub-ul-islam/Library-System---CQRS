package org.example.core_service.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Core Service
 * File        : BookInstanceBorrowedEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class BookInstanceBorrowedEvent {

    private final String orderId;
    private final String bookInstanceId;
    private final Boolean isBorrowed;
    private final String reason;
    private final String borrowedBy;
    private final LocalDateTime borrowedAt;
}

