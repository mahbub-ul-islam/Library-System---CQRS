package org.example.core_service.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Created by  : Mahbub
 * Date        : 9/12/2025
 * Project     : Core Service
 * File        : MakeBookInstanceAvailableCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class MakeBookInstanceAvailableCommand {

    @TargetAggregateIdentifier
    private final String bookInstanceId;

    private final String orderId;
    private final String isbn;
    private final String reason;
    private final String releasedBy;
    private final String releasedAt;
}
