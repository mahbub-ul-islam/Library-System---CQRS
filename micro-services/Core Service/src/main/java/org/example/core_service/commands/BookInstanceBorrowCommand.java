package org.example.core_service.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Core Service
 * File        : BookInstanceBorrowCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookInstanceBorrowCommand {

    @TargetAggregateIdentifier
    private final String bookInstanceId;

    private final String orderId;
    private final String reason;
    private final String borrowedBy;
    private final LocalDateTime borrowedAt;
}

