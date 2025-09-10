package org.example.library_catalog_service.command.repository;

import org.example.library_catalog_service.command.model.IsbnCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/6/2025
 * Project     : Library Catalog Service
 * File        : IsbnRepository
 */

@Repository
public interface IsbnRepository extends JpaRepository<IsbnCatalog, String> {

    Optional<IsbnCatalog> findByIsbn(String isbn);
}
