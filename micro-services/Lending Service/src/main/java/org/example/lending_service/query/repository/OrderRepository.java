package org.example.lending_service.query.repository;

import org.example.lending_service.query.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderRepository
 */

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByIsDeletedFalse();

    Optional<Order> findByOrderIdAndIsDeletedFalse(String orderId);

}

