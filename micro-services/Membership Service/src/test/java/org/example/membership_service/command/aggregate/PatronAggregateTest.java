package org.example.membership_service.command.aggregate;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.example.membership_service.command.event.PatronConfirmingEvent;
import org.example.membership_service.command.event.PatronRegisteredEvent;
import org.example.membership_service.query.enums.PatronStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronAggregateTest
 */

class PatronAggregateTest {

    private AggregateTestFixture<PatronAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(PatronAggregate.class);
    }

    @Test
    void OnRegisterCommand() {

        RegisterPatronCommand command = new RegisterPatronCommand(
                "PAT-001",
                "John Doe",
                "john@example.com",
                "123456789",
                PatronStatus.ELIGIBLE,
                LocalDateTime.of(2025, 9, 16, 6, 0),
                "membership-service"
        );

        PatronRegisteredEvent expectedEvent = new PatronRegisteredEvent(
                command.getPatronId(),
                command.getName(),
                command.getEmail(),
                command.getPhone(),
                command.getPatronStatus(),
                command.getCreatedAt(),
                command.getCreatedBy()
        );


        fixture.givenNoPriorActivity()
                .when(command)
                .expectEvents(expectedEvent);

    }

    @Test
    void OnConfirmCommand() {

        PatronRegisteredEvent priorEvent = new PatronRegisteredEvent(
                "PAT-002",
                "Jane Smith",
                "jane@example.com",
                "987654321",
                PatronStatus.ELIGIBLE,
                LocalDateTime.of(2025, 9, 15, 10, 0),
                "membership-service"
        );

        PatronConfirmedCommand command = new PatronConfirmedCommand(
                "PAT-002",
                "ORD-789",
                PatronStatus.BORROWED,
                false,
                "Confirmed by admin",
                "admin-user",
                LocalDateTime.of(2025, 9, 16, 6, 0)
        );

        PatronConfirmingEvent expectedEvent = PatronConfirmingEvent.builder()
                .patronId("PAT-002")
                .orderId("ORD-789")
                .patronStatus(PatronStatus.BORROWED)
                .isEligible(false)
                .reason("Confirmed by admin")
                .requestedBy("admin-user")
                .requestedAt(LocalDateTime.of(2025, 9, 16, 6, 0))
                .build();


        fixture.given(priorEvent)
                .when(command)
                .expectEvents(expectedEvent);

    }


}