package org.example.library_catalog_service.query.repository;

import org.example.library_catalog_service.query.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : BookRepository
 */

@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    Optional<Book> findByIsbnAndIsDeletedFalse(String isbn);
    List<Book> findByIsDeletedFalse();

//    boolean existsByIsbnAndIsDeletedFalse(String isbn);
//    List<Book> findByAuthorContainingIgnoreCaseAndIsDeletedFalse(String author);
//    List<Book> findByTitleContainingIgnoreCaseAndIsDeletedFalse(String title);

}
