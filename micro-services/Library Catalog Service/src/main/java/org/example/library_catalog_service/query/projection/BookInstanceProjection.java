package org.example.library_catalog_service.query.projection;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.example.library_catalog_service.command.event.BookInstanceBorrowingEvent;
import org.example.library_catalog_service.command.event.BookInstanceCreatedEvent;
import org.example.library_catalog_service.command.event.BookInstanceReleasedEvent;
import org.example.library_catalog_service.command.event.BookInstanceReservationEvent;
import org.example.library_catalog_service.query.enums.BookStatus;
import org.example.library_catalog_service.query.model.Book;
import org.example.library_catalog_service.query.model.BookInstance;
import org.example.library_catalog_service.query.repository.BookInstanceRepository;
import org.example.library_catalog_service.query.repository.BookRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : CreateBookInstanceEvent
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class BookInstanceProjection {

    private final BookRepository bookRepository;
    private final BookInstanceRepository bookInstanceRepository;

    @EventHandler
    public void on(BookInstanceCreatedEvent event) {
        Optional<Book> bookOpt = resolveBookOrRetry(event, 1);

        if (bookOpt.isEmpty()) {
            return;
        }

        Book book = bookOpt.get();

        BookInstance bookInstance = BookInstance.builder()
                .instanceId(event.getInstanceId())
                .book(book)
                .status(event.getStatus())
                .isAvailable(true)
                .isDeleted(false)
                .createdAt(event.getCreatedAt())
                .createdBy(event.getCreatedBy())
                .build();

        bookInstanceRepository.save(bookInstance);
        updateBook(book);

        log.info("📗 BookInstance [{}] created for ISBN [{}]. Total: {}, Available: {}",
                event.getInstanceId(), event.getIsbn(), book.getTotal(), book.getQuantity());

    }

    private Optional<Book> resolveBookOrRetry(BookInstanceCreatedEvent event, int attempt) {
        Optional<Book> bookOptional = bookRepository.findByIsbnAndIsDeletedFalse(event.getIsbn());

        if (bookOptional.isEmpty()) {
            if (attempt > 3) {
                log.error("Max retries reached for BookInstance [{}] — skipping projection", event.getInstanceId());
                return Optional.empty();
            }
            log.warn("Book not found or deleted for ISBN: {} — scheduling retry [{}]", event.getIsbn(), attempt);
            Executors.newSingleThreadScheduledExecutor().schedule(() -> {
                log.info("🔁 Retrying BookInstance projection [{}], attempt {}", event.getInstanceId(), attempt);
                on(event); // Retry the same handler
            }, 500L * attempt, TimeUnit.MILLISECONDS);

            return Optional.empty();
        }
        return bookOptional;
    }

    private void updateBook(Book book) {
        book.setTotal(book.getTotal() + 1);
        book.setQuantity(book.getQuantity() + 1);
        book.setAvailable(true);

        bookRepository.save(book);
    }

    @EventHandler
    public void on(BookInstanceReservationEvent event) {
        BookInstance instance = bookInstanceRepository.getReferenceById(event.getInstanceId());

        instance.setStatus(event.getStatus());
        instance.setIsAvailable(false);
        instance.setUpdatedAt(event.getUpdatedAt());
        instance.setUpdatedBy(event.getUpdatedBy());

        bookInstanceRepository.save(instance);

        updateBookOnReservation(instance.getBook());

        log.info("📕 BookInstance [{}] reserved. Status: {}, UpdatedBy: {}",
                event.getInstanceId(), event.getStatus(), event.getUpdatedBy());
    }

    private void updateBookOnReservation(Book book) {
        int newQuantity = Math.max(0, book.getQuantity() - 1);
        book.setQuantity(newQuantity);
        book.setAvailable(newQuantity > 0);

        bookRepository.save(book);

        log.info("📊 Book [{}] updated after reservation. Available: {}",
                book.getIsbn(), book.getQuantity());
    }

    @EventHandler
    public void on(BookInstanceBorrowingEvent event) {
        BookInstance instance = bookInstanceRepository.getReferenceById(event.getBookInstanceId());

        instance.setStatus(event.getStatus());
        instance.setIsAvailable(false); // Borrowed instances are not available
        instance.setUpdatedAt(event.getUpdatedAt());
        instance.setUpdatedBy(event.getUpdatedBy());

        bookInstanceRepository.save(instance);

        log.info("📗 BookInstance [{}] marked as BORROWED. Status: {}, UpdatedBy: {}",
                event.getBookInstanceId(), event.getStatus(), event.getUpdatedBy());
    }


    @EventHandler
    public void on(BookInstanceReleasedEvent event) {
        BookInstance instance = bookInstanceRepository.getReferenceById(event.getBookInstanceId());

        instance.setStatus(event.getStatus());
        instance.setIsAvailable(true);
        instance.setUpdatedAt(event.getReleasedAt());
        instance.setUpdatedBy(event.getReleasedBy());

        bookInstanceRepository.save(instance);

        updateBookOnRelease(instance.getBook());


        log.info("📘 BookInstance [{}] released. Reason: {}, UpdatedBy: {}",
                event.getBookInstanceId(), event.getReason(), event.getReleasedBy());
    }

    private void updateBookOnRelease(Book book) {
        int newQuantity = Math.max(0, book.getQuantity() + 1);
        book.setQuantity(newQuantity);
        book.setAvailable(newQuantity > 0);

        bookRepository.save(book);

        log.info("📊 Book [{}] updated after reservation canceled. Available: {}",
                book.getIsbn(), book.getQuantity());
    }

}
