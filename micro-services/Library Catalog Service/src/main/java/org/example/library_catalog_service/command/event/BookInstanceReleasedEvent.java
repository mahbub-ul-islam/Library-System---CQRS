package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/15/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceReleasedEvent
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookInstanceReleasedEvent {

    private final String orderId;
    private final String bookInstanceId;

    private final BookStatus status;
    private final String reason;
    private final String releasedBy;
    private final LocalDateTime releasedAt;
}

