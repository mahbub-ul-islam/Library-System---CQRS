package org.example.membership_service.command.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.example.core_service.commands.PatronConfirmingCommand;
import org.example.core_service.events.PatronConfirmationFailedEvent;
import org.example.core_service.events.PatronConfirmedEvent;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.command.event.PatronConfirmingEvent;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.model.Patron;
import org.example.membership_service.query.repository.PatronRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/11/2025
 * Project     : Membership Service
 * File        : PatronCommandHandler
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class PatronCommandHandler {

    private final PatronRepository patronRepository;
    private final CommandGateway commandGateway;
    private final EventGateway eventGateway;

    private String orderId;

    @CommandHandler
    public void handle(PatronConfirmingCommand command) {
        log.info("🔐 Handling PatronConfirmingCommand for orderId={}, patronId={}",
                command.getOrderId(), command.getPatronId());

        this.orderId = command.getOrderId();

        Optional<Patron> optionalPatron = patronRepository.findByPatronIdAndIsDeletedFalse(command.getPatronId());

        if (optionalPatron.isEmpty()) {
            applyConfirmationFailed(command, "Patron not found");
            return;
        }

        Patron patron = optionalPatron.get();

        if (!patron.getPatronStatus().equals(PatronStatus.ELIGIBLE)
                || !patron.getIsEligible() ) {
            applyConfirmationFailed(command, "Patron is not eligible");
            return;
        }


        PatronConfirmedCommand confirmedCommand = PatronConfirmedCommand.builder()
                .patronId(command.getPatronId())
                .orderId(command.getOrderId())
                .patronStatus(PatronStatus.BORROWED)
                .isEligible(false)
                .reason("Patron eligibility confirmed for borrowing")
                .requestedBy(command.getRequestedBy())
                .build();

        commandGateway.send(confirmedCommand);


        // send to lending service
        PatronConfirmedEvent patronConfirmedEvent = PatronConfirmedEvent.builder()
                .orderId(command.getOrderId())
                .patronId(command.getPatronId())
                .isEligible(true)
                .reason("Patron eligibility confirmed for borrowing")
                .confirmedBy("membership-service")
                .confirmedAt(LocalDateTime.now())
                .build();

        eventGateway.publish(patronConfirmedEvent);
        log.info("📢 Published PatronConfirmedEvent for orderId={}, patronId={}",
                patronConfirmedEvent.getOrderId(), patronConfirmedEvent.getPatronId());
    }

    private void applyConfirmationFailed(PatronConfirmingCommand command, String reason) {
        log.warn("❌ Patron confirmation failed for patronId={}, reason={}",
                command.getPatronId(), reason);

        PatronConfirmationFailedEvent patronConfirmationFailedEvent = PatronConfirmationFailedEvent.builder()
                .orderId(command.getOrderId())
                .patronId(command.getPatronId())
                .reason(reason)
                .requestedBy("membership-service")
                .build();

        eventGateway.publish(patronConfirmationFailedEvent);
    }

}

