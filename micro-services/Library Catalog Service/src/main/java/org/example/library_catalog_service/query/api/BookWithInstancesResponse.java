package org.example.library_catalog_service.query.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookWithInstancesResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookWithInstancesResponse {

    private String isbn;
    private String title;
    private String author;
    private Integer quantity;
    private Integer total;
    private boolean isAvailable;
    private List<BookInstanceResponse> instances;
}

