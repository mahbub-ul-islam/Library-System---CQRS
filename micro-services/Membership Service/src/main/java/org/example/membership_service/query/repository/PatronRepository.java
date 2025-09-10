package org.example.membership_service.query.repository;

import org.example.membership_service.query.model.Patron;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronRepository
 */

@Repository
public interface PatronRepository extends JpaRepository<Patron, String > {

    List<Patron> findByIsDeletedFalse();

    Optional<Patron> findByPatronIdAndIsDeletedFalse(String patronId);

}
