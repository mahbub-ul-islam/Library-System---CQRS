package org.example.library_catalog_service.command.commands;

import lombok.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : CreateBookCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class CreateBookCommand {

    @TargetAggregateIdentifier
    private final String isbn;
    private final String title;
    private final String author;

    private final LocalDateTime createdAt;
    private final String createdBy;
}
