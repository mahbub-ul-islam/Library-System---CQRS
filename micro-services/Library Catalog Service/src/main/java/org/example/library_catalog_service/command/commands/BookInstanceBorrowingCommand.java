package org.example.library_catalog_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceBorrowingCommand
 */

@Getter
@Builder
@AllArgsConstructor
public class BookInstanceBorrowingCommand {

    @TargetAggregateIdentifier
    private final String instanceId;
    private final BookStatus status;
    private final String borrowedBy;
    private final LocalDateTime borrowedAt;
}

