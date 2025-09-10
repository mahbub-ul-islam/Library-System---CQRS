package org.example.library_catalog_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : UpdateBookQuantityCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookReservationCommand {

    @TargetAggregateIdentifier
    private final String isbn;

    private final int delta;

    private final LocalDateTime updatedAt;
    private final String updatedBy;

}
