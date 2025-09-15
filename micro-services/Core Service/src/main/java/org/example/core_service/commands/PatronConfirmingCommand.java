package org.example.core_service.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Core Service
 * File        : PatronConfirmingCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class PatronConfirmingCommand {

    @TargetAggregateIdentifier
    private final String patronId;

    private final String orderId;
    private final String requestedBy;
}

