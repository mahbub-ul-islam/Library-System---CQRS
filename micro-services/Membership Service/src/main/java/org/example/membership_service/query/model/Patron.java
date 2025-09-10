package org.example.membership_service.query.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.membership_service.query.enums.PatronStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : Patron
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity
@Table(name = "patrons",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"email"})},
        indexes = @Index(name = "patron_id", columnList = "patron_id, is_deleted"))
public class Patron {

    @Id
    @NotBlank
    @Column(name = "patron_id", nullable = false, unique = true)
    private String patronId;

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @Email
    @NotBlank
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phone")
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PatronStatus patronStatus;


    @Column(name = "is_eligible", nullable = false)
    private Boolean isEligible;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted ;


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

