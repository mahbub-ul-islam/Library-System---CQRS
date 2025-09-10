package org.example.lending_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Lending Service
 * File        : MembershipConfirmedCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class MembershipConfirmedCommand {

    @TargetAggregateIdentifier
    private final String orderId;

    private final String patronId;
    private final OrderStatus orderStatus;
    private final String reason;
    private final String confirmedBy;
    private final LocalDateTime confirmedAt;
}

