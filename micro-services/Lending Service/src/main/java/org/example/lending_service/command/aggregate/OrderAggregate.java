package org.example.lending_service.command.aggregate;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.lending_service.command.commands.*;
import org.example.lending_service.command.event.*;
import org.example.lending_service.query.enums.OrderStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderAggregate
 */

@Slf4j
@Aggregate
@NoArgsConstructor
public class OrderAggregate {

    @AggregateIdentifier
    private String orderId;

    private String patronId;
    private String isbn;
    private OrderStatus status;
    private String reason;

    private String updatedBy;
    private LocalDateTime updatedAt;

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                command.getOrderId(),
                command.getPatronId(),
                command.getIsbn(),
                command.getStatus(),
                command.getReason(),
                command.getCreatedAt(),
                command.getCreatedBy()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
//        log.info("Creating OrderAggregate with orderId={}", event.getOrderId());
        this.orderId = event.getOrderId();
        this.patronId = event.getPatronId();
        this.isbn = event.getIsbn();
        this.status = event.getStatus();
        this.reason = event.getReason();
        this.updatedBy = event.getCreatedBy();
        this.updatedAt = event.getCreatedAt();
    }

    @CommandHandler
    public void handle(OrderBookInstanceReservedCommand command) {
        log.info("Handling OrderBookInstanceReservedCommand for orderId={}, instanceId={}",
                command.getOrderId(), command.getBookInstanceId());

        OrderBookInstanceReservedEvent event = OrderBookInstanceReservedEvent.builder()
                .orderId(command.getOrderId())
                .bookInstanceId(command.getBookInstanceId())
                .isbn(command.getIsbn())
                .status(command.getStatus())
                .reason(command.getReason())
                .reservedBy(command.getReservedBy())
                .reservedAt(command.getReservedAt())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderBookInstanceReservedEvent event) {
        log.info("Order [{}] updated to BOOK_RESERVED with instance [{}] by {}",
                event.getOrderId(), event.getBookInstanceId(), event.getReservedBy());

        this.status = event.getStatus();
        this.reason = event.getReason();
        this.updatedBy = event.getReservedBy();
        this.updatedAt = event.getReservedAt();
    }

    @CommandHandler
    public void handle(MembershipConfirmedCommand command) {
        log.info("📥 Handling MembershipConfirmedCommand for orderId={}, patronId={}",
                command.getOrderId(), command.getPatronId());

        MembershipConfirmedEvent event = MembershipConfirmedEvent.builder()
                .orderId(command.getOrderId())
                .patronId(command.getPatronId())
                .status(command.getOrderStatus())
                .reason(command.getReason())
                .confirmedBy(command.getConfirmedBy())
                .confirmedAt(command.getConfirmedAt())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(MembershipConfirmedEvent event) {
        log.info("📦 Applying MembershipConfirmedEvent for orderId={}, patronId={}, status={}",
                event.getOrderId(), event.getPatronId(), event.getStatus());

        this.status = event.getStatus();
        this.reason = event.getReason();
        this.updatedBy = event.getConfirmedBy();
        this.updatedAt = event.getConfirmedAt();
    }

    @CommandHandler
    public void handle(LendingCompletedCommand command) {
        log.info("📥 Handling LendingCompletedCommand for orderId={}, completedBy={}",
                command.getOrderId(), command.getCompletedBy());

        LendingCompletedEvent event = LendingCompletedEvent.builder()
                .orderId(command.getOrderId())
                .completedBy(command.getCompletedBy())
                .completedAt(command.getCompletedAt())
                .reason(command.getReason())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(LendingCompletedEvent event) {
        log.info("✅ Order [{}] marked as COMPLETED by [{}] at [{}]",
                event.getOrderId(), event.getCompletedBy(), event.getCompletedAt());

        this.status = OrderStatus.COMPLETED;
        this.reason = event.getReason();
        this.updatedBy = event.getCompletedBy();
        this.updatedAt = event.getCompletedAt();
    }

    @CommandHandler
    public void handle(OrderFailedCommand command) {
        log.warn("⛔ Handling OrderFailedCommand for orderId={}, reason={}", command.getOrderId(), command.getReason());

        OrderFailedEvent event = OrderFailedEvent.builder()
                .orderId(command.getOrderId())
                .status(command.getStatus())
                .reason(command.getReason())
                .failedBy(command.getFailedBy())
                .failedAt(LocalDateTime.now()) // Or pass from command if needed
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(OrderFailedEvent event) {
        log.warn("⛔ Order [{}] marked as FAILED by [{}] at [{}], reason={}",
                event.getOrderId(), event.getFailedBy(), event.getFailedAt(), event.getReason());

        this.status = OrderStatus.CANCELLED;
        this.reason = event.getReason();
        this.updatedBy = event.getFailedBy();
        this.updatedAt = event.getFailedAt();
    }


}

