package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceCreatedEvent
 */

@Getter
@ToString
@AllArgsConstructor
public class BookInstanceCreatedEvent {

    private final String instanceId;
    private final String isbn;
    private final BookStatus status;

    private final LocalDateTime createdAt;
    private final String createdBy;
}
