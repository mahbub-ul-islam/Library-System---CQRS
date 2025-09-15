package org.example.membership_service.command.service;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;
import org.example.core_service.utility.snowflake.snowflake.SnowFlakeIdGenerator;
import org.example.membership_service.command.api.RegisterPatronRequest;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.example.membership_service.command.model.PatronLookup;
import org.example.membership_service.command.repository.PatronLookupRepository;
import org.example.membership_service.exception.DuplicateEmailException;
import org.example.membership_service.query.enums.PatronStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.Matchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronServiceImplTest
 */

@ExtendWith(MockitoExtension.class)
class PatronServiceImplTest {

    @Mock
    private SnowFlakeIdGenerator snowFlakeIdGenerator;

    @Mock
    private CommandGateway commandGateway;

    @Mock
    private PatronLookupRepository patronLookupRepository;

    private PatronServiceImpl patronService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        patronService = new PatronServiceImpl(snowFlakeIdGenerator, commandGateway, patronLookupRepository);
    }

    @Test
    void registerPatronSuccessfully() {

        RegisterPatronRequest request = new RegisterPatronRequest(
                "John Doe",
                "john@example.com",
                "123456789"
        );

        when(patronLookupRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(snowFlakeIdGenerator.generateId()).thenReturn("1001");


        String patronId = patronService.registerPatron(request);

        assertEquals("PAT-1001", patronId);


        ArgumentCaptor<PatronLookup> lookupCaptor = ArgumentCaptor.forClass(PatronLookup.class);
        verify(patronLookupRepository).save(lookupCaptor.capture());

        PatronLookup savedLookup = lookupCaptor.getValue();
        assertEquals("john@example.com", savedLookup.getEmail());


        ArgumentCaptor<RegisterPatronCommand> commandCaptor = ArgumentCaptor.forClass(RegisterPatronCommand.class);
        verify(commandGateway).send(commandCaptor.capture());

        RegisterPatronCommand dispatchedCommand = commandCaptor.getValue();
        assertEquals("PAT-1001", dispatchedCommand.getPatronId());
        assertEquals("John Doe", dispatchedCommand.getName());
        assertEquals("john@example.com", dispatchedCommand.getEmail());
        assertEquals("123456789", dispatchedCommand.getPhone());
        assertEquals(PatronStatus.ELIGIBLE, dispatchedCommand.getPatronStatus());

    }

    @Test
    void registerPatronThrowException() {

        RegisterPatronRequest request = new RegisterPatronRequest(
                "Jane Smith", "jane@example.com", "987654321"
        );

        when(patronLookupRepository.existsByEmail("jane@example.com")).thenReturn(true);


        DuplicateEmailException ex = assertThrows(DuplicateEmailException.class, () -> {
            patronService.registerPatron(request);
        });

        ErrorDto error = ex.getError();

        assertEquals("EMAIL_CONFLICT", error.getCode());
        assertEquals("A patron with this email already exists", error.getMessage());
        assertEquals("jane@example.com", error.getMetadata().get("email"));
        assertEquals(409, error.getStatus());
        assertEquals(Severity.ERROR, error.getSeverity());

    }
}