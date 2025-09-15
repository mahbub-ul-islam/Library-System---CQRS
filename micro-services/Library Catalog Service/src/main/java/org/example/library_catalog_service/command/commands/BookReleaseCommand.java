package org.example.library_catalog_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/15/2025
 * Project     : Library Catalog Service
 * File        : BookReleaseCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookReleaseCommand {

    @TargetAggregateIdentifier
    private final String isbn;

    private final int delta; // Typically a positive number to increase quantity

    private final String updatedBy;
    private final LocalDateTime updatedAt;
}

