package org.example.library_catalog_service.query.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookResponse {

    private String isbn;
    private String title;
    private String author;
    private Integer quantity;
    private Integer total;
    private boolean isAvailable;
}
