package org.example.library_catalog_service.command.aggregate;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.library_catalog_service.command.commands.BookInstanceBorrowingCommand;
import org.example.library_catalog_service.command.commands.BookInstanceReleaseCommand;
import org.example.library_catalog_service.command.commands.CreateBookInstanceCommand;
import org.example.library_catalog_service.command.commands.BookInstanceReservationCommand;
import org.example.library_catalog_service.command.event.BookInstanceBorrowingEvent;
import org.example.library_catalog_service.command.event.BookInstanceCreatedEvent;
import org.example.library_catalog_service.command.event.BookInstanceReleasedEvent;
import org.example.library_catalog_service.command.event.BookInstanceReservationEvent;
import org.example.library_catalog_service.exception.InvalidStateException;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceAggregate
 */

@Slf4j
@Aggregate
@NoArgsConstructor
public class BookInstanceAggregate {

    private static final String LOG_INSTANCE_CREATED = "📒 BookInstanceAggregate created — instanceId={}";
    private static final String LOG_INSTANCE_RESERVED = "📕 BookInstance [{}] reserved successfully";
    private static final String LOG_ALREADY_RESERVED = "⚠️ Reservation rejected — BookInstance [{}] is already reserved";
    private static final String LOG_INSTANCE_RELEASED = "📘 BookInstance [{}] marked as AVAILABLE by [{}] at [{}]";
    private static final String LOG_ALREADY_AVAILABLE = "⚠️ Release rejected — BookInstance [{}] is already available";


    @AggregateIdentifier
    private String instanceId;
    private String isbn;
    private BookStatus status;

    private String updateBy;
    private LocalDateTime updateAt;

    @CommandHandler
    public BookInstanceAggregate(CreateBookInstanceCommand command) {
        BookInstanceCreatedEvent bookInstanceCreatedEvent =
                new BookInstanceCreatedEvent(
                        command.getInstanceId(),
                        command.getIsbn(),
                        command.getStatus(),
                        command.getCreatedAt(),
                        command.getCreatedBy()
                );
        AggregateLifecycle.apply(bookInstanceCreatedEvent);
    }

    @EventSourcingHandler
    public void on(BookInstanceCreatedEvent event) {
        log.info(LOG_INSTANCE_CREATED, event.getInstanceId());
        this.instanceId = event.getInstanceId();
        this.isbn = event.getIsbn();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(BookInstanceReservationCommand command) {
        if (this.status == BookStatus.RESERVED) {
            log.warn(LOG_ALREADY_RESERVED, command.getInstanceId());
            throw new InvalidStateException(
                    "BookInstance",
                    "instanceId",
                    instanceId,
                    "BookInstance is already reserved"
            );

        }

        BookInstanceReservationEvent event = new BookInstanceReservationEvent(
                command.getInstanceId(),
                command.getIsbn(),
                command.getStatus(),
                command.getUpdatedAt(),
                command.getUpdatedBy()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(BookInstanceReservationEvent event) {
        log.info(LOG_INSTANCE_RESERVED, event.getInstanceId());
        this.status = BookStatus.RESERVED;
        this.updateBy = event.getUpdatedBy();
        this.updateAt = event.getUpdatedAt();
    }

    @CommandHandler
    public void handle(BookInstanceBorrowingCommand command) {
        if (this.status == BookStatus.BORROWED) {
            log.warn("⚠️ Borrowing rejected — BookInstance [{}] is already borrowed", command.getInstanceId());
            throw new InvalidStateException(
                    "BookInstance",
                    "instanceId",
                    instanceId,
                    "BookInstance is already borrowed"
            );
        }

        BookInstanceBorrowingEvent event = BookInstanceBorrowingEvent.builder()
                .bookInstanceId(command.getInstanceId())
                .status(command.getStatus())
                .updatedAt(command.getBorrowedAt())
                .updatedBy(command.getBorrowedBy())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(BookInstanceBorrowingEvent event) {
        log.info("📗 BookInstance [{}] marked as BORROWED by [{}] at [{}]",
                event.getBookInstanceId(), event.getUpdatedBy(), event.getUpdatedAt());

        this.status = event.getStatus();
        this.updateBy = event.getUpdatedBy();
        this.updateAt = event.getUpdatedAt();
    }

    @CommandHandler
    public void handle(BookInstanceReleaseCommand command) {
        if (this.status == BookStatus.AVAILABLE) {
            log.warn(LOG_ALREADY_AVAILABLE, command.getInstanceId());
            throw new InvalidStateException(
                    "BookInstance",
                    "instanceId",
                    instanceId,
                    "BookInstance is already available"
            );
        }

        BookInstanceReleasedEvent event = BookInstanceReleasedEvent.builder()
                .bookInstanceId(command.getInstanceId())
                .status(command.getStatus())
                .reason(command.getReason())
                .releasedBy(command.getReleasedBy())
                .releasedAt(command.getReleasedAt())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(BookInstanceReleasedEvent event) {
        log.info(LOG_INSTANCE_RELEASED, event.getBookInstanceId(), event.getReleasedBy(), event.getReleasedAt());
        this.status = event.getStatus();
        this.updateBy = event.getReleasedBy();
        this.updateAt = event.getReleasedAt();
    }

}
