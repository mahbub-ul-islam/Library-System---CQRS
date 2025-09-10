package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : BookReservedEvent
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookReservationEvent {

    private final String isbn;
    private final Integer delta;
    private final LocalDateTime updatedAt;
    private final String updatedBy;
}
