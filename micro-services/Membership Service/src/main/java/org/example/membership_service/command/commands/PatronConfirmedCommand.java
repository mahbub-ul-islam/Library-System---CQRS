package org.example.membership_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.membership_service.query.enums.PatronStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Membership Service
 * File        : PatronConfirmingCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class PatronConfirmedCommand {

    @TargetAggregateIdentifier
    private final String patronId;

    private final String orderId;
    private final PatronStatus patronStatus;
    private final Boolean isEligible;
    private final String reason;

    private final String requestedBy;
    private final LocalDateTime requestedAt;
}

