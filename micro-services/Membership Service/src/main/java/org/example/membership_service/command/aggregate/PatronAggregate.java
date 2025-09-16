package org.example.membership_service.command.aggregate;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.example.membership_service.command.event.PatronConfirmingEvent;
import org.example.membership_service.command.event.PatronRegisteredEvent;
import org.example.membership_service.query.enums.PatronStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronAggregate
 */

@Slf4j
@NoArgsConstructor
@Aggregate(snapshotTriggerDefinition = "membershipServiceSnapshot")
public class PatronAggregate {

    @AggregateIdentifier
    private String patronId;

    private String name;
    private String email;
    private String phone;
    private PatronStatus patronStatus;
    private Boolean isEligible;

    private String updatedBy;
    private LocalDateTime updatedAt;

    @CommandHandler
    public PatronAggregate(RegisterPatronCommand command) {
        PatronRegisteredEvent event = new PatronRegisteredEvent(
                command.getPatronId(),
                command.getName(),
                command.getEmail(),
                command.getPhone(),
                command.getPatronStatus(),
                command.getCreatedAt(),
                command.getCreatedBy()
        );
        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(PatronRegisteredEvent event) {
        log.info("Creating PatronAggregate with patronId={}", event.getPatronId());
        this.patronId = event.getPatronId();
        this.name = event.getName();
        this.email = event.getEmail();
        this.phone = event.getPhone();
        this.patronStatus = event.getPatronStatus();
        this.isEligible = true;
    }

    @CommandHandler
    public void handle(PatronConfirmedCommand command) {
        log.info("📥 Handling PatronConfirmedCommand for patronId={}, orderId={}",
                command.getPatronId(), command.getOrderId());

        PatronConfirmingEvent event = PatronConfirmingEvent.builder()
                .patronId(command.getPatronId())
                .orderId(command.getOrderId())
                .patronStatus(command.getPatronStatus())
                .isEligible(command.getIsEligible())
                .reason(command.getReason())
                .requestedBy(command.getRequestedBy())
                .requestedAt(command.getRequestedAt())
                .build();

        AggregateLifecycle.apply(event);
    }

    @EventSourcingHandler
    public void on(PatronConfirmingEvent event) {
        log.info("📦 Applying PatronConfirmedEvent for patronId={}, status={}, eligible={}",
                event.getPatronId(), event.getPatronStatus(), event.getIsEligible());

        this.patronStatus = event.getPatronStatus();
        this.isEligible = event.getIsEligible();
        this.updatedBy = event.getRequestedBy();
        this.updatedAt = event.getRequestedAt();
    }

}

