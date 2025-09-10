package org.example.library_catalog_service.query.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.library_catalog_service.query.enums.BookStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/3/2025
 * Project     : Library Catalog Service
 * File        : BookInstance
 */

@NoArgsConstructor
@AllArgsConstructor
@Data
@ToString(exclude = "book")
@Builder
@Entity
@Table(name = "book_instances", indexes = {
        @Index(name = "idx_instances_by_book", columnList = "book_isbn, is_deleted")
})
public class BookInstance {

    @Id
    @Column(name = "instance_id", nullable = false)
    private String instanceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_isbn", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookStatus status;


    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted;


    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted_by")
    private String deletedBy;
}
