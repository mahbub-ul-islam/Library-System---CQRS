package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceBorrowingEvent
 */

@Getter
@Builder
@AllArgsConstructor
public class BookInstanceBorrowingEvent {

    private final String bookInstanceId;
    private final BookStatus status;
    private final LocalDateTime updatedAt;
    private final String updatedBy;
}

