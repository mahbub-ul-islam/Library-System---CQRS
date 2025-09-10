package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceReservedEvent
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookInstanceReservationEvent {

    private final String instanceId;
    private final String isbn;
    private final BookStatus status;
    private final LocalDateTime updatedAt;
    private final String updatedBy;
}

