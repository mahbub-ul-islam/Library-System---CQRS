package org.example.library_catalog_service.query.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.library_catalog_service.query.api.BookResponse;
import org.example.library_catalog_service.query.api.BookWithInstancesResponse;
import org.example.library_catalog_service.query.service.BookQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookQueryController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Book Query API", description = "API for retrieving books in the library catalog")
@RestController
@RequestMapping("/api/v1")
public class BookQueryController {

    private final BookQueryService bookQueryService;

    @GetMapping("/books")
    public CompletableFuture<List<BookResponse>> getAllBooks() {
        log.info("Received request to get all books");
        return bookQueryService.getAllBooks();
    }

    @GetMapping("/with-instances")
    public CompletableFuture<List<BookWithInstancesResponse>> getAllBooksWithInstances() {
        log.info("Received request to get all books with instances");
        return bookQueryService.getAllBooksWithInstances();
    }


}
