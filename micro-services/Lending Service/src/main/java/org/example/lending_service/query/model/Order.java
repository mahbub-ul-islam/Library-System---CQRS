package org.example.lending_service.query.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : Order
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity
@Table(name = "orders",
        indexes = @Index(name = "idx_order", columnList = "isbn, book_instance_id, patron_id, is_deleted"))
public class Order {

    @Id
    @NotBlank
    @Column(name = "order_id", nullable = false, unique = true)
    private String orderId;

    @NotBlank
    @Column(name = "patron_id", nullable = false)
    private String patronId;

    @NotBlank
    @Column(name = "isbn", nullable = false)
    private String isbn;

    @Column(name = "book_instance_id")
    private String bookInstanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Column(name = "reason")
    private String reason;


    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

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

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted_by")
    private String deletedBy;
}

