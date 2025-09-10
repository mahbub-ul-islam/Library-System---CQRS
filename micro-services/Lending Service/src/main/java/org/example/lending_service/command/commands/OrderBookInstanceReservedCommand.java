package org.example.lending_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Lending Service
 * File        : OrderBookInstanceReservedCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class OrderBookInstanceReservedCommand {

    @TargetAggregateIdentifier
    private final String orderId;
    private final String patronId;
    private final String bookInstanceId;
    private final String isbn;
    private final OrderStatus status;
    private final String reason;

    private final String reservedBy;
    private final LocalDateTime reservedAt;
}
