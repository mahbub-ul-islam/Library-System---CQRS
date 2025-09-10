package org.example.library_catalog_service.command.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.example.core_service.commands.BookInstanceBorrowCommand;
import org.example.core_service.commands.ReserveBookCommand;
import org.example.core_service.events.BookInstanceBorrowedEvent;
import org.example.core_service.events.BookInstanceReservedEvent;
import org.example.core_service.events.BookReservationFailedEvent;
import org.example.library_catalog_service.command.commands.BookInstanceBorrowingCommand;
import org.example.library_catalog_service.command.commands.BookInstanceReservationCommand;
import org.example.library_catalog_service.command.commands.BookReservationCommand;
import org.example.library_catalog_service.query.enums.BookStatus;
import org.example.library_catalog_service.query.model.Book;
import org.example.library_catalog_service.query.model.BookInstance;
import org.example.library_catalog_service.query.repository.BookInstanceRepository;
import org.example.library_catalog_service.query.repository.BookRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : LibraryCommandHandler
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class LibraryCommandHandler {

    private static final String LOG_RECEIVED_COMMAND = "📨 Received ReserveBookCommand for orderId={}, isbn={}";
    private static final String LOG_BOOK_NOT_FOUND = "❌ Book not found in catalog for ISBN: {}";
    private static final String LOG_BOOK_FOUND = "📘 Book found: isbn={}, title={}, availableQuantity={}";
    private static final String LOG_NO_COPIES = "❌ No available copies for ISBN: {}";
    private static final String LOG_DISPATCHED_BOOK_UPDATE = "📦 Dispatched UpdateBookQuantityCommand for ISBN: {}";
    private static final String LOG_NO_INSTANCE = "❌ No available book instance found for ISBN: {}";
    private static final String LOG_DISPATCHED_INSTANCE_UPDATE = "📦 Dispatched UpdateBookInstanceStatusCommand for instanceId: {}";
    private static final String LOG_RESERVATION_SUCCESS = "🎉 Reservation successful — BookInstanceReservedEvent emitted for orderId: {}";
    private static final String LOG_RESERVATION_FAILED = "🚫 Reservation failed — orderId={}, isbn={}, reason={}";


    private final CommandGateway commandGateway;
    private final EventGateway eventGateway;
    private final BookRepository bookRepository;
    private final BookInstanceRepository bookInstanceRepository;

    @CommandHandler
    public void handle(ReserveBookCommand command) {
        String orderId = command.getOrderId();
        String isbn = command.getIsbn();
        String requestedBy = command.getRequestedBy();

        log.info(LOG_RECEIVED_COMMAND, orderId, isbn);

        // Book Part
        Optional<Book> optionalBook = bookRepository.findByIsbnAndIsDeletedFalse(isbn);
        if (optionalBook.isEmpty()) {
            log.warn(LOG_BOOK_NOT_FOUND, isbn);
            sendReservationFailed(orderId, isbn, "Book not found in catalog");
            return;
        }

        Book book = optionalBook.get();
        log.info(LOG_BOOK_FOUND, book.getIsbn(), book.getTitle(), book.getQuantity());

        if (book.getQuantity() <= 0) {
            log.warn(LOG_NO_COPIES, isbn);
            sendReservationFailed(orderId, isbn, "No available copies");
            return;
        }

        BookReservationCommand bookReservationCommand = BookReservationCommand.builder()
                .isbn(isbn)
                .delta(-1)
                .updatedBy(requestedBy)
                .build();

        commandGateway.send(bookReservationCommand);
        log.info(LOG_DISPATCHED_BOOK_UPDATE, isbn);

        // Book Instance Part
        Optional<BookInstance> optionalBookInstance =
                bookInstanceRepository.findFirstByBook_IsbnAndStatusAndIsAvailableTrueAndIsDeletedFalse(
                        isbn, BookStatus.AVAILABLE);

        if (optionalBookInstance.isEmpty()) {
            log.warn(LOG_NO_INSTANCE, isbn);
            sendReservationFailed(orderId, isbn, "No available book instance");
            return;
        }

        BookInstance bookInstance = optionalBookInstance.get();

        BookInstanceReservationCommand bookInstanceReservationCommand = BookInstanceReservationCommand.builder()
                .instanceId(bookInstance.getInstanceId())
                .isbn(isbn)
                .status(BookStatus.RESERVED)
                .updatedBy(requestedBy)
                .build();

        commandGateway.send(bookInstanceReservationCommand);
        log.info(LOG_DISPATCHED_INSTANCE_UPDATE, bookInstance.getInstanceId());

        // Sent Reserved Event
        BookInstanceReservedEvent reservedEvent = new BookInstanceReservedEvent(
                orderId, isbn, bookInstance.getInstanceId(), "library-catalog-service");

        eventGateway.publish(reservedEvent);
        log.info(LOG_RESERVATION_SUCCESS, orderId);
    }

    private void sendReservationFailed(String orderId, String isbn, String reason) {
        log.warn(LOG_RESERVATION_FAILED, orderId, isbn, reason);

        BookReservationFailedEvent failureEvent = new BookReservationFailedEvent(
                orderId, isbn, "library-catalog-service", reason);
        commandGateway.send(failureEvent);
    }

    @CommandHandler
    public void handle(BookInstanceBorrowCommand command) {
        String orderId = command.getOrderId();
        String instanceId = command.getBookInstanceId();
        String borrowedBy = command.getBorrowedBy();
        LocalDateTime borrowedAt = command.getBorrowedAt();
        String reason = command.getReason();

        log.info("📨 Received BookInstanceBorrowCommand for orderId={}, instanceId={}", orderId, instanceId);

        Optional<BookInstance> optionalInstance = bookInstanceRepository
                .findByInstanceIdAndIsAvailableFalseAndIsDeletedFalse(instanceId);

        if (optionalInstance.isEmpty()) {
            log.warn("❌ Book instance not found or not available for instanceId: {}", instanceId);
            // Optionally emit a failure event here
            return;
        }

//        send a command for book to update
        BookInstanceBorrowingCommand borrowingCommand = BookInstanceBorrowingCommand.builder()
                .instanceId(instanceId)
                .status(BookStatus.BORROWED)
                .borrowedBy(borrowedBy)
                .build();

        commandGateway.send(borrowingCommand);
        log.info("📦 Dispatched BookInstanceBorrowingCommand for instanceId={}", instanceId);



        BookInstanceBorrowedEvent event = BookInstanceBorrowedEvent.builder()
                .orderId(orderId)
                .bookInstanceId(instanceId)
                .isBorrowed(true)
                .reason("Book borrowed successfully")
                .borrowedBy("library-catalog-service")
                .borrowedAt(borrowedAt)
                .build();

        eventGateway.publish(event);
        log.info("🎉 BookInstanceBorrowedEvent published for orderId={}", orderId);
    }

}

