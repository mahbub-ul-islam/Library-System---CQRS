package org.example.lending_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Lending Service
 * File        : OrderFailedCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class OrderFailedCommand {

    @TargetAggregateIdentifier
    private final String orderId;

    private final OrderStatus status;
    private final String reason;
    private final String failedBy;
    private final LocalDateTime failedAt;
}

