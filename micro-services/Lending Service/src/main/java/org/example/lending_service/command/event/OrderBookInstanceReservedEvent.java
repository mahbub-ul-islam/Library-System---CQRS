package org.example.lending_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Lending Service
 * File        : OrderBookInstanceReservedEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class OrderBookInstanceReservedEvent {
    private final String orderId;

    private final String bookInstanceId;
    private final String isbn;
    private final OrderStatus status;
    private final String reason;
    private final String reservedBy;
    private final LocalDateTime reservedAt;
}

