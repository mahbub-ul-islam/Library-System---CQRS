package org.example.library_catalog_service.query.repository;

import org.example.library_catalog_service.query.enums.BookStatus;
import org.example.library_catalog_service.query.model.BookInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : BookInstanceRepository
 */

@Repository
public interface BookInstanceRepository extends JpaRepository<BookInstance, String> {

    List<BookInstance> findByBookIsbnAndIsDeletedFalse(String isbn);

    Optional<BookInstance> findByInstanceIdAndIsDeletedFalse(String instanceId);

    Optional<BookInstance> findByInstanceIdAndIsAvailableFalseAndIsDeletedFalse(String instanceId);

    Optional<BookInstance> findFirstByBook_IsbnAndStatusAndIsAvailableTrueAndIsDeletedFalse(String isbn, BookStatus status);

}
