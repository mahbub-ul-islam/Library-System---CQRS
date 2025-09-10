package org.example.lending_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : CreateOrderCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class CreateOrderCommand {

    @TargetAggregateIdentifier
    private final String orderId;

    private final String patronId;
    private final String isbn;
    private final OrderStatus status;
    private final String reason;

    private final LocalDateTime createdAt;
    private final String createdBy;
}

