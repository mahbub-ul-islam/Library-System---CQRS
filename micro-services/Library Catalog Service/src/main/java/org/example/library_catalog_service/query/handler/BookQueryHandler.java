package org.example.library_catalog_service.query.handler;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.example.library_catalog_service.query.api.BookResponse;
import org.example.library_catalog_service.query.repository.BookRepository;
import org.example.library_catalog_service.query.query_object.GetAllBooksQuery;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookQueryHandler
 */

@Component
@RequiredArgsConstructor
public class BookQueryHandler {

    private final BookRepository bookRepository;

    @QueryHandler
    public List<BookResponse> handle(GetAllBooksQuery query) {
        return bookRepository.findByIsDeletedFalse().stream()
                .map(book -> new BookResponse(
                        book.getIsbn(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getQuantity(),
                        book.getTotal(),
                        book.isAvailable()
                ))
                .collect(Collectors.toList());
    }
}

