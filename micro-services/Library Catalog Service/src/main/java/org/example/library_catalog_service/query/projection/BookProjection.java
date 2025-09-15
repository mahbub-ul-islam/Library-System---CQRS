package org.example.library_catalog_service.query.projection;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.example.core_service.domainexception.ResourceNotFoundException;
import org.example.library_catalog_service.command.event.BookCreatedEvent;
import org.example.library_catalog_service.command.event.BookReleasedEvent;
import org.example.library_catalog_service.command.event.BookReservationEvent;
import org.example.library_catalog_service.query.model.Book;
import org.example.library_catalog_service.query.repository.BookRepository;
import org.springframework.stereotype.Component;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : BookProjection
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class BookProjection {

    private static final String LOG_BOOK_CREATED = "📝 Book record created without instances — ISBN: {}";
    private static final String LOG_BOOK_UPDATED = "🛠️ Book [{}] updated after reservation intent.";
    private static final String LOG_BOOK_NOT_FOUND = "❌ Book not found in catalog for ISBN: {}";
    private static final String LOG_BOOK_RELEASED = "📗 Book [{}] updated after release intent.";


    private final BookRepository bookRepository;

    @EventHandler
    public void on(BookCreatedEvent event) {
        Book book = Book.builder()
                .isbn(event.getIsbn())
                .title(event.getTitle())
                .author(event.getAuthor())
                .quantity(0)
                .total(0)
                .isAvailable(false)
                .isDeleted(false)
                .createdAt(event.getCreatedAt())
                .createdBy(event.getCreatedBy())
                .build();

        bookRepository.save(book);
        log.info(LOG_BOOK_CREATED, event.getIsbn());
    }

    @EventHandler
    public void on(BookReservationEvent event) {
        Book book = bookRepository.findByIsbnAndIsDeletedFalse(event.getIsbn())
                .orElseThrow(() -> {
                    log.warn(LOG_BOOK_NOT_FOUND, event.getIsbn());
                    return new ResourceNotFoundException("Book", "isbn", event.getIsbn());
                });

//        book.setQuantity(book.getQuantity() + event.getDelta());
        book.setAvailable(book.getQuantity() > 0);
        book.setUpdatedAt(event.getUpdatedAt());
        book.setUpdatedBy(event.getUpdatedBy());

        bookRepository.save(book);
        log.info(LOG_BOOK_UPDATED, event.getIsbn());
    }

    @EventHandler
    public void on(BookReleasedEvent event) {
        Book book = bookRepository.findByIsbnAndIsDeletedFalse(event.getIsbn())
                .orElseThrow(() -> {
                    log.warn(LOG_BOOK_NOT_FOUND, event.getIsbn());
                    return new ResourceNotFoundException("Book", "isbn", event.getIsbn());
                });

//        book.setQuantity(book.getQuantity() + event.getDelta());
        book.setAvailable(book.getQuantity() > 0);
        book.setUpdatedAt(event.getUpdatedAt());
        book.setUpdatedBy(event.getUpdatedBy());

        bookRepository.save(book);
        log.info(LOG_BOOK_RELEASED, event.getIsbn());
    }

}
