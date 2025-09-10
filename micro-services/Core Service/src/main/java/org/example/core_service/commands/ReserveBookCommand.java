package org.example.core_service.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Core Service
 * File        : ReserveBookCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class ReserveBookCommand {

    @TargetAggregateIdentifier
    private final String isbn;

    private final String orderId;

    private final String requestedBy;
}
