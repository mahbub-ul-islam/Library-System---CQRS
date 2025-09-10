package org.example.library_catalog_service.command.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.library_catalog_service.command.api.BookRequest;
import org.example.library_catalog_service.command.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : BookController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Book Command API", description = "API for managing books in the library catalog")
@RestController
@RequestMapping("/api/v1")
public class BookCommandController {

    private final BookService bookService;

    @PostMapping("/books")
    public ResponseEntity<String> createBook(@Valid @RequestBody BookRequest request,
                                             BindingResult bindingResult) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body("Invalid book data: " + bindingResult.getAllErrors());
        }
        log.info("Received request to create book: {}", request);
        String result = bookService.createBook(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}
