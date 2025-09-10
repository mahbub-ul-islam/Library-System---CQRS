package org.example.membership_service.command.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronLookup
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "patron_lookup")
public class PatronLookup {

    @Id
    @Column(name = "email", nullable = false, unique = true)
    private String email;
}

