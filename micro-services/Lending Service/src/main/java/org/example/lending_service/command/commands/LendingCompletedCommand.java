package org.example.lending_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Lending Service
 * File        : LendingCompletedCommand
 */
@Getter
@Builder
@AllArgsConstructor
public class LendingCompletedCommand {

    @TargetAggregateIdentifier
    private final String orderId;

    private final String reason;
    private final String completedBy;
    private final LocalDateTime completedAt;
}

