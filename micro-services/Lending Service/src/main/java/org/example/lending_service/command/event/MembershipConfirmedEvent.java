package org.example.lending_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Lending Service
 * File        : MembershipConfirmedEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class MembershipConfirmedEvent {

    private final String orderId;
    private final String patronId;
    private final OrderStatus status;
    private final String reason;
    private final String confirmedBy;
    private final LocalDateTime confirmedAt;
}

