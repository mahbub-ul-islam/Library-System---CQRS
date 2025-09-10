package org.example.library_catalog_service.command.commands;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : CreateBookInstanceCommand
 */

@Getter
@ToString
@Builder
public class CreateBookInstanceCommand {

    @TargetAggregateIdentifier
    private final String instanceId;
    private final String isbn;
    private final BookStatus status;

    private final LocalDateTime createdAt;
    private final String createdBy;
}
