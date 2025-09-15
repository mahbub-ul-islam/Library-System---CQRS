package org.example.library_catalog_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/15/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceReleaseCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookInstanceReleaseCommand {

    @TargetAggregateIdentifier
    private final String instanceId;

    private final String isbn;
    private final BookStatus status;
    private final String reason;
    private final String releasedBy;
    private final LocalDateTime releasedAt;
}
