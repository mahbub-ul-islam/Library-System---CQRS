package org.example.library_catalog_service.command.aggregate;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.library_catalog_service.command.commands.BookReleaseCommand;
import org.example.library_catalog_service.command.commands.CreateBookCommand;
import org.example.library_catalog_service.command.commands.BookReservationCommand;
import org.example.library_catalog_service.command.event.BookCreatedEvent;
import org.example.library_catalog_service.command.event.BookReleasedEvent;
import org.example.library_catalog_service.command.event.BookReservationEvent;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : BookAggregate
 */

@Slf4j
@Aggregate
@NoArgsConstructor
public class BookAggregate {

    @AggregateIdentifier
    private String isbn;
    private String title;
    private String author;

    @CommandHandler
    public BookAggregate(CreateBookCommand command) {
        log.info("📨 Handling CreateBookCommand: {}", command);

        BookCreatedEvent event = new BookCreatedEvent(
                command.getIsbn(),
                command.getTitle(),
                command.getAuthor(),
                command.getCreatedAt(),
                command.getCreatedBy()
        );

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(BookCreatedEvent event) {
        log.info("📦 Applying BookCreatedEvent: {}", event);
        this.isbn = event.getIsbn();
        this.title = event.getTitle();
        this.author = event.getAuthor();
    }

    @CommandHandler
    public void handle(BookReservationCommand command) {
        log.info("📨 Handling ReserveBookCommand: {}", command);

        BookReservationEvent event = BookReservationEvent.builder()
                .isbn(command.getIsbn())
                .delta(command.getDelta())
                .updatedAt(command.getUpdatedAt())
                .updatedBy(command.getUpdatedBy())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(BookReservationEvent event) {
        log.info("📦 Applying BookReservedEvent: {}", event);
    }

    @CommandHandler
    public void handle(BookReleaseCommand command) {
        log.info("📨 Handling BookReleaseCommand: {}", command);

        BookReleasedEvent event = BookReleasedEvent.builder()
                .isbn(command.getIsbn())
                .delta(command.getDelta())
                .updatedAt(command.getUpdatedAt())
                .updatedBy(command.getUpdatedBy())
                .build();

        AggregateLifecycle.apply(event);
    }

    // 📦 Book Release Event Handler
    @EventSourcingHandler
    public void on(BookReleasedEvent event) {
        log.info("📦 Applying BookReleasedEvent: {}", event);
        // Optionally update internal state if needed
    }

}

