package org.example.library_catalog_service.command.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.core_service.utility.snowflake.snowflake.SnowFlakeIdGenerator;
import org.example.library_catalog_service.command.api.BookRequest;
import org.example.library_catalog_service.command.commands.CreateBookCommand;
import org.example.library_catalog_service.command.commands.CreateBookInstanceCommand;
import org.example.library_catalog_service.command.model.IsbnCatalog;
import org.example.library_catalog_service.command.repository.IsbnRepository;
import org.example.library_catalog_service.exception.IsbnConflictException;
import org.example.library_catalog_service.query.enums.BookStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : BookService
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final IsbnRepository isbnRepository;
    private final SnowFlakeIdGenerator snowFlakeIdGenerator;
    private final CommandGateway commandGateway;

    @Transactional
    public String createBook(BookRequest bookRequest) {
        Optional<IsbnCatalog> existingIsbn = isbnRepository.findByIsbn(bookRequest.getIsbn());

        if (existingIsbn.isPresent()) {
            IsbnCatalog catalog = existingIsbn.get();
            if (!catalog.getAuthor().equals(bookRequest.getAuthor()) ||
                    !catalog.getTitle().equals(bookRequest.getTitle())) {
                log.error("Same ISBN must have consistent title and author");
                throw new IsbnConflictException(catalog.getIsbn(), catalog.getTitle(), catalog.getAuthor());
            }
        } else {
            isbnRepository.save(new IsbnCatalog(
                    bookRequest.getIsbn(),
                    bookRequest.getTitle(),
                    bookRequest.getAuthor()
            ));
            registerNewBook(bookRequest);
        }

        String bookInstanceId = registerNewBookInstance(bookRequest.getIsbn());
        log.info("Created BookInstance with ID: {}", bookInstanceId);
        return bookInstanceId;
    }

    private void registerNewBook(BookRequest bookRequest) {
        CreateBookCommand createBookCommand = CreateBookCommand.builder()
                .isbn(bookRequest.getIsbn())
                .title(bookRequest.getTitle())
                .author(bookRequest.getAuthor())
                .build();

        commandGateway.send(createBookCommand);
        log.info("Dispatched CreateBookCommand for ISBN: {}", bookRequest.getIsbn());
    }

    private String registerNewBookInstance(String isbn) {
        String bookInstanceId = "BINS-" + snowFlakeIdGenerator.generateId();

        CreateBookInstanceCommand createBookInstanceCommand = CreateBookInstanceCommand.builder()
                .instanceId(bookInstanceId)
                .isbn(isbn)
                .status(BookStatus.AVAILABLE)
                .build();

        commandGateway.send(createBookInstanceCommand);
        log.info("Dispatched CreateBookInstanceCommand for instance ID: {}", bookInstanceId);
        return bookInstanceId;
    }
}
