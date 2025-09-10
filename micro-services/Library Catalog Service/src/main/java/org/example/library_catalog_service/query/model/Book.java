package org.example.library_catalog_service.query.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by  : Mahbub
 * Date        : 9/3/2025
 * Project     : Library Catalog Service
 * File        : Book
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity
@Table(name = "books",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"isbn"})},
        indexes = @Index(name = "idx_isbn", columnList = "isbn, is_deleted"))
public class Book {

    @Id
    @NotBlank
    @Column(name = "isbn", nullable = false, unique = true)
    private String isbn;

    @NotBlank
    @Column(name = "title", nullable = false)
    private String title;

    @NotBlank
    @Column(name = "author", nullable = false)
    private String author;

    @Min(0)
    @Column(name = "quantity")
    private Integer quantity = 0;

    @Min(0)
    @Column(name = "total")
    private Integer total = 0;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<BookInstance> items = new ArrayList<>();


    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted_by")
    private String deletedBy;
}
