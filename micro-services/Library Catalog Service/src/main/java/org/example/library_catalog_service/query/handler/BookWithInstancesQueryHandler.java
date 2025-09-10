package org.example.library_catalog_service.query.handler;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.example.library_catalog_service.query.api.BookInstanceResponse;
import org.example.library_catalog_service.query.api.BookWithInstancesResponse;
import org.example.library_catalog_service.query.repository.BookRepository;
import org.example.library_catalog_service.query.query_object.GetAllBooksWithInstancesQuery;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookWithInstancesQueryHandler
 */

@Component
@RequiredArgsConstructor
public class BookWithInstancesQueryHandler {

    private final BookRepository bookRepository;

    @QueryHandler
    public List<BookWithInstancesResponse> handle(GetAllBooksWithInstancesQuery query) {
        return bookRepository.findByIsDeletedFalse().stream()
                .map(book -> new BookWithInstancesResponse(
                        book.getIsbn(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getQuantity(),
                        book.getTotal(),
                        book.isAvailable(),
                        book.getItems().stream()
                                .filter(instance -> Boolean.FALSE.equals(instance.getIsDeleted()))
                                .map(instance -> new BookInstanceResponse(
                                        instance.getInstanceId(),
                                        instance.getIsAvailable(),
                                        instance.getStatus()
                                ))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

}
