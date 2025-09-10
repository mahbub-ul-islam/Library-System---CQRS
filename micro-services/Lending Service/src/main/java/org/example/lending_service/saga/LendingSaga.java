package org.example.lending_service.saga;

import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandCallback;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.CommandResultMessage;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.spring.stereotype.Saga;
import org.example.core_service.commands.BookInstanceBorrowCommand;
import org.example.core_service.commands.PatronConfirmingCommand;
import org.example.core_service.commands.ReserveBookCommand;
import org.example.core_service.events.BookInstanceBorrowedEvent;
import org.example.core_service.events.BookInstanceReservedEvent;
import org.example.core_service.events.BookReservationFailedEvent;
import org.example.core_service.events.PatronConfirmedEvent;
import org.example.lending_service.command.commands.LendingCompletedCommand;
import org.example.lending_service.command.commands.MembershipConfirmedCommand;
import org.example.lending_service.command.commands.OrderBookInstanceReservedCommand;
import org.example.lending_service.command.event.LendingCompletedEvent;
import org.example.lending_service.command.event.MembershipConfirmedEvent;
import org.example.lending_service.command.event.OrderBookInstanceReservedEvent;
import org.example.lending_service.command.event.OrderCreatedEvent;
import org.example.lending_service.query.enums.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Lending Service
 * File        : LendingSaga
 */
@Slf4j
@Saga
public class LendingSaga {

    @Autowired
    private transient CommandGateway commandGateway;
    @Autowired
    private transient QueryGateway queryGateway;

    private String orderId;
    private String patronId;
    private String isbn;
    private String instanceId;

    @StartSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderCreatedEvent orderCreatedEvent) {
        this.orderId = orderCreatedEvent.getOrderId();
        this.patronId = orderCreatedEvent.getPatronId();
        this.isbn = orderCreatedEvent.getIsbn();

        ReserveBookCommand reserveBookCommand = ReserveBookCommand.builder()
                .isbn(orderCreatedEvent.getIsbn())
                .orderId(orderCreatedEvent.getOrderId())
                .requestedBy("lending-service")
                .build();

        log.info("OrderCreatedEvent handled for orderId: {} and isbn: {}",
                orderCreatedEvent.getOrderId(), orderCreatedEvent.getIsbn());

        commandGateway.send(reserveBookCommand);
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(BookInstanceReservedEvent event) {
        this.instanceId = event.getBookInstanceId();

        log.info("📘 BookInstance [{}] reserved for orderId: {}, isbn: {}",
                event.getBookInstanceId(), event.getOrderId(), event.getIsbn());

        OrderBookInstanceReservedCommand command = OrderBookInstanceReservedCommand.builder()
                .orderId(event.getOrderId())
                .bookInstanceId(event.getBookInstanceId())
                .isbn(event.getIsbn())
                .status(OrderStatus.BOOK_RESERVED)
                .reservedBy(event.getReservedBy())
                .reason("Book instance reserved by library-catalog-service")
                .build();

        log.info("📦 Dispatching OrderBookInstanceReservedCommand for orderId={}, instanceId={}",
                event.getOrderId(), event.getBookInstanceId());

        commandGateway.send(command);
    }


    @SagaEventHandler(associationProperty = "orderId")
    public void on(OrderBookInstanceReservedEvent event) {
        log.info("✅ Order [{}] marked as BOOK_RESERVED with instance [{}] by [{}] at [{}]",
                event.getOrderId(), event.getBookInstanceId(), event.getReservedBy(), event.getReservedAt());

        PatronConfirmingCommand command =
                PatronConfirmingCommand.builder()
                        .orderId(event.getOrderId())
                        .patronId(this.patronId)
                        .requestedBy("lending-service")
                        .build();

        log.info("📦 Dispatching OrderMembershipVerifiedCommand for orderId={}", event.getOrderId());
        commandGateway.send(command);
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(PatronConfirmedEvent event) {
        log.info("✅ Patron confirmed for orderId={}, patronId={}, eligible={}, by={}, at={}",
                event.getOrderId(), event.getPatronId(), event.getIsEligible(),
                event.getConfirmedBy(), event.getConfirmedAt());
        OrderStatus status;
        if (event.getIsEligible()) {
            status = OrderStatus.MEMBERSHIP_CONFIRMED;
        } else {
            log.warn("⛔ Patron is not eligible, skipping membership confirmation for orderId={}", event.getOrderId());
            return;
        }

        MembershipConfirmedCommand membershipConfirmedCommand =
            MembershipConfirmedCommand.builder()
                    .orderId(event.getOrderId())
                    .patronId(event.getPatronId())
                    .orderStatus(status)
                    .reason(event.getReason())
                    .confirmedBy(event.getConfirmedBy())
                    .build();

        commandGateway.send(membershipConfirmedCommand);
        log.info("📦 Dispatched MembershipConfirmedCommand for orderId={}", event.getOrderId());
    }


    @SagaEventHandler(associationProperty = "orderId")
    public void on(MembershipConfirmedEvent event) {
        log.info("📥 Received MembershipConfirmedEvent for orderId={}, patronId={}, by={}, at={}",
                event.getOrderId(), event.getPatronId(), event.getConfirmedBy(), event.getConfirmedAt());

        BookInstanceBorrowCommand command = BookInstanceBorrowCommand.builder()
                .orderId(event.getOrderId())
                .bookInstanceId(this.instanceId)
                .borrowedBy("lending-service")
                .reason("Membership confirmed, proceeding to borrow book")
                .build();

        commandGateway.send(command);
        log.info("📦 Dispatched BookInstanceBorrowCommand for orderId={}, instanceId={}",
                event.getOrderId(), this.instanceId);

    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(BookInstanceBorrowedEvent event) {
        log.info("📥 Received BookInstanceBorrowedEvent for orderId={}, instanceId={}, by={}, at={}",
                event.getOrderId(), event.getBookInstanceId(), event.getBorrowedBy(), event.getBorrowedAt());

        // Transition to COMPLETED or trigger finalization
        LendingCompletedCommand command = LendingCompletedCommand.builder()
                .orderId(event.getOrderId())
                .completedBy(event.getBorrowedBy())
                .completedAt(event.getBorrowedAt())
                .reason(event.getReason())
                .build();

        commandGateway.send(command);
        log.info("✅ Dispatched LendingCompletedCommand for orderId={}", event.getOrderId());
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(LendingCompletedEvent event) {
        log.info("🏁 LendingCompletedEvent received for orderId={}, completedBy={}, at={}",
                event.getOrderId(), event.getCompletedBy(), event.getCompletedAt());

        SagaLifecycle.end();
        log.info("🧹 LendingSaga ended for orderId={}", event.getOrderId());
    }


//    @SagaEventHandler(associationProperty = "orderId")
//    public void on(BookReservationFailedEvent event) {
//        log.warn("🚫 Reservation failed for orderId: {}, isbn: {}, reason: {}",
//                event.getOrderId(), event.getIsbn(), event.getReason());
//
//        // Optionally trigger compensating actions here (e.g., notify user, rollback, etc.)
//
//        SagaLifecycle.end(); // Ends the saga cleanly
//    }

}
