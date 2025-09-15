package org.example.membership_service.command.handler;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.example.core_service.commands.PatronConfirmingCommand;
import org.example.core_service.events.PatronConfirmationFailedEvent;
import org.example.core_service.events.PatronConfirmedEvent;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.model.Patron;
import org.example.membership_service.query.repository.PatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.hamcrest.Matchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronCommandHandlerTest
 */

@ExtendWith(MockitoExtension.class)
class PatronCommandHandlerTest {

    @Mock
    private PatronRepository patronRepository;

    @Mock
    private CommandGateway commandGateway;

    @Mock
    private EventGateway eventGateway;

    @InjectMocks
    private PatronCommandHandler handler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        handler = new PatronCommandHandler(patronRepository, commandGateway, eventGateway);
    }


    @Test
    void handlePatronConfirmingCommand() {

        Patron patron = Patron.builder()
                .patronId("PAT-001")
                .patronStatus(PatronStatus.ELIGIBLE)
                .isEligible(true)
                .isDeleted(false)
                .build();

        when(patronRepository.findByPatronIdAndIsDeletedFalse("PAT-001"))
                .thenReturn(Optional.of(patron));

        PatronConfirmingCommand command = PatronConfirmingCommand.builder()
                .patronId("PAT-001")
                .orderId("ORD-123")
                .requestedBy("admin-user")
                .build();


        handler.handle(command);

        ArgumentCaptor<PatronConfirmedCommand> commandCaptor = ArgumentCaptor.forClass(PatronConfirmedCommand.class);
        verify(commandGateway).send(commandCaptor.capture());

        PatronConfirmedCommand sentCommand = commandCaptor.getValue();
        assertEquals("PAT-001", sentCommand.getPatronId());
        assertEquals("ORD-123", sentCommand.getOrderId());
        assertEquals(PatronStatus.BORROWED, sentCommand.getPatronStatus());
        assertFalse(sentCommand.getIsEligible());
        assertEquals("admin-user", sentCommand.getRequestedBy());
        assertEquals("Patron eligibility confirmed for borrowing", sentCommand.getReason());


        ArgumentCaptor<PatronConfirmedEvent> eventCaptor = ArgumentCaptor.forClass(PatronConfirmedEvent.class);
        verify(eventGateway).publish(eventCaptor.capture());

        PatronConfirmedEvent publishedEvent = eventCaptor.getValue();
        assertEquals("PAT-001", publishedEvent.getPatronId());
        assertEquals("ORD-123", publishedEvent.getOrderId());
        assertTrue(publishedEvent.getIsEligible());
        assertEquals("membership-service", publishedEvent.getConfirmedBy());
        assertEquals("Patron eligibility confirmed for borrowing", publishedEvent.getReason());
        assertNotNull(publishedEvent.getConfirmedAt());
    }


    @Test
    void handlePatronConfirmingCommandWhenPatronNotFound() {

        when(patronRepository.findByPatronIdAndIsDeletedFalse("PAT-404"))
                .thenReturn(Optional.empty());

        PatronConfirmingCommand command = PatronConfirmingCommand.builder()
                .patronId("PAT-404")
                .orderId("ORD-404")
                .requestedBy("admin-user")
                .build();


        handler.handle(command);


        ArgumentCaptor<PatronConfirmationFailedEvent> captor = ArgumentCaptor.forClass(PatronConfirmationFailedEvent.class);
        verify(eventGateway).publish(captor.capture());

        PatronConfirmationFailedEvent failedEvent = captor.getValue();
        assertEquals("PAT-404", failedEvent.getPatronId());
        assertEquals("ORD-404", failedEvent.getOrderId());
        assertEquals("Patron not found", failedEvent.getReason());
        assertEquals("membership-service", failedEvent.getRequestedBy());
    }

    @Test
    void handlePatronConfirmingCommandWhenPatronIsNotEligible() {

        Patron patron = Patron.builder()
                .patronId("PAT-002")
                .patronStatus(PatronStatus.SUSPENDED)
                .isEligible(false)
                .isDeleted(false)
                .build();

        when(patronRepository.findByPatronIdAndIsDeletedFalse("PAT-002"))
                .thenReturn(Optional.of(patron));

        PatronConfirmingCommand command = PatronConfirmingCommand.builder()
                .patronId("PAT-002")
                .orderId("ORD-789")
                .requestedBy("admin-user")
                .build();


        handler.handle(command);

        ArgumentCaptor<PatronConfirmationFailedEvent> captor = ArgumentCaptor.forClass(PatronConfirmationFailedEvent.class);
        verify(eventGateway).publish(captor.capture());

        PatronConfirmationFailedEvent failedEvent = captor.getValue();
        assertEquals("PAT-002", failedEvent.getPatronId());
        assertEquals("ORD-789", failedEvent.getOrderId());
        assertEquals("Patron is not eligible", failedEvent.getReason());
        assertEquals("membership-service", failedEvent.getRequestedBy());
    }
}
