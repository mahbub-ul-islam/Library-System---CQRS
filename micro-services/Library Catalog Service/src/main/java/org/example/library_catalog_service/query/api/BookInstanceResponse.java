package org.example.library_catalog_service.query.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.library_catalog_service.query.enums.BookStatus;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookInstanceResponse {

    private String instanceId;
    private Boolean isAvailable;
    private BookStatus status;
}
