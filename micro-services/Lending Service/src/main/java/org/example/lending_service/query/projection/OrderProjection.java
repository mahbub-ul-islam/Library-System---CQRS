package org.example.lending_service.query.projection;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.example.core_service.domainexception.ResourceNotFoundException;
import org.example.lending_service.command.event.*;
import org.example.lending_service.query.enums.OrderStatus;
import org.example.lending_service.query.model.Order;
import org.example.lending_service.query.repository.OrderRepository;
import org.springframework.stereotype.Component;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderProjection
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProjection {

    private final OrderRepository orderRepository;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        Order order = new Order();
        order.setOrderId(event.getOrderId());
        order.setPatronId(event.getPatronId());
        order.setIsbn(event.getIsbn());
        order.setStatus(event.getStatus());
        order.setReason(event.getReason());

        order.setIsActive(true);
        order.setIsDeleted(false);

        order.setCreatedAt(event.getCreatedAt());
        order.setCreatedBy(event.getCreatedBy());

        orderRepository.save(order);
        log.info("📘 Order created with ID: {}", event.getOrderId());
    }

    @EventHandler
    public void on(OrderBookInstanceReservedEvent event) {
        String orderId = event.getOrderId();
        String instanceId = event.getBookInstanceId();

        Order order = getOrder(orderId);

        order.setBookInstanceId(instanceId);
        order.setStatus(event.getStatus());
        order.setReason(event.getReason());
        order.setUpdatedBy(event.getReservedBy());
        order.setUpdatedAt(event.getReservedAt());

        orderRepository.save(order);

        log.info("📘 Order [{}] marked as BOOK_RESERVED with instance [{}] by [{}] at [{}]",
                orderId, instanceId, event.getReservedBy(), event.getReservedAt());
    }

    @EventHandler
    public void on(MembershipConfirmedEvent event) {
        String orderId = event.getOrderId();

        Order order = getOrder(orderId);

        order.setStatus(OrderStatus.MEMBERSHIP_CONFIRMED);
        order.setReason(event.getReason());
        order.setUpdatedBy(event.getConfirmedBy());
        order.setUpdatedAt(event.getConfirmedAt());

        orderRepository.save(order);

        log.info("📘 Order [{}] marked as MEMBERSHIP_CONFIRMED by [{}] at [{}]",
                orderId, event.getConfirmedBy(), event.getConfirmedAt());
    }

    @EventHandler
    public void on(LendingCompletedEvent event) {
        String orderId = event.getOrderId();

        Order order = getOrder(orderId);

        order.setStatus(OrderStatus.COMPLETED);
        order.setReason(event.getReason());
        order.setUpdatedBy(event.getCompletedBy());
        order.setUpdatedAt(event.getCompletedAt());

        orderRepository.save(order);

        log.info("✅ Order [{}] marked as COMPLETED by [{}] at [{}]",
                orderId, event.getCompletedBy(), event.getCompletedAt());
    }

    @EventHandler
    public void on(OrderFailedEvent event) {
        String orderId = event.getOrderId();

        Order order = getOrder(orderId);

        order.setStatus(event.getStatus());
        order.setReason(event.getReason());
        order.setIsActive(false);
        order.setUpdatedBy(event.getFailedBy());
        order.setUpdatedAt(event.getFailedAt());

        orderRepository.save(order);

        log.warn("⛔ Order [{}] marked as FAILED by [{}] at [{}], reason={}",
                orderId, event.getFailedBy(), event.getFailedAt(), event.getReason());
    }


    private Order getOrder(String orderId) {
        return orderRepository.findByOrderIdAndIsDeletedFalse(orderId)
                .orElseThrow(() -> {
                    log.warn("❌ Order not found for ID: {}", orderId);
                    return new ResourceNotFoundException("Order", "orderId", orderId);
                });
    }

}
