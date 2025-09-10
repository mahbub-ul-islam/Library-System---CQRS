package org.example.lending_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Lending Service
 * File        : LendingCompletedEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class LendingCompletedEvent {

    private final String orderId;
    private final String completedBy;
    private final LocalDateTime completedAt;
    private final String reason;
}

