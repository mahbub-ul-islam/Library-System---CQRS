package org.example.membership_service.command.repository;

import org.example.membership_service.command.model.PatronLookup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronLookupRepository
 */

@Repository
public interface PatronLookupRepository extends JpaRepository<PatronLookup, String> {
    boolean existsByEmail(String email);
}
