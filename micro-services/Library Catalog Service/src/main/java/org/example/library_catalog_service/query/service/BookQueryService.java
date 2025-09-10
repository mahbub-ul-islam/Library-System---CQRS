package org.example.library_catalog_service.query.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.example.library_catalog_service.query.api.BookResponse;
import org.example.library_catalog_service.query.api.BookWithInstancesResponse;
import org.example.library_catalog_service.query.query_object.GetAllBooksQuery;
import org.example.library_catalog_service.query.query_object.GetAllBooksWithInstancesQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookQueryService
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class BookQueryService {

    private final QueryGateway queryGateway;

    public CompletableFuture<List<BookResponse>> getAllBooks() {
        return queryGateway.query(
                new GetAllBooksQuery(),
                ResponseTypes.multipleInstancesOf(BookResponse.class)
        );
    }

    public CompletableFuture<List<BookWithInstancesResponse>> getAllBooksWithInstances() {
        return queryGateway.query(
                new GetAllBooksWithInstancesQuery(),
                ResponseTypes.multipleInstancesOf(BookWithInstancesResponse.class)
        );
    }


}
