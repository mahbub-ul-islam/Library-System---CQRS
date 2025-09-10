package org.example.library_catalog_service.command.api;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : BookRequest
 */

@Getter
@ToString
@AllArgsConstructor
public class BookRequest {

    @NotBlank(message = "ISBN must not be blank")
    private final String isbn;

    @NotBlank(message = "Title must not be blank")
    private final String title;

    @NotBlank(message = "Author must not be blank")
    private final String author;
}
