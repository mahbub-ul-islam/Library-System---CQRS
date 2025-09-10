package org.example.library_catalog_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : BookCreatedEvent
 */

@Getter
@ToString
@AllArgsConstructor
public class BookCreatedEvent {

    private final String isbn;
    private final String title;
    private final String author;

    private final LocalDateTime createdAt;
    private final String createdBy;
}

