package org.example.membership_service.query.projection;

import org.example.core_service.domainexception.ResourceNotFoundException;
import org.example.core_service.exception.ErrorDto;
import org.example.core_service.exception.Severity;
import org.example.membership_service.command.event.PatronConfirmingEvent;
import org.example.membership_service.command.event.PatronRegisteredEvent;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.model.Patron;
import org.example.membership_service.query.repository.PatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronProjectionTest
 */

class PatronProjectionTest {

    @Mock
    private PatronRepository patronRepository;

    @InjectMocks
    private PatronProjection patronProjection;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void onPatronRegisteredEvent() {

        PatronRegisteredEvent event = new PatronRegisteredEvent(
                "PAT-001", "John Doe", "john@example.com", "123456789",
                PatronStatus.ELIGIBLE, LocalDateTime.now(), "membership-service"
        );


        patronProjection.on(event);


        ArgumentCaptor<Patron> captor = ArgumentCaptor.forClass(Patron.class);
        verify(patronRepository).save(captor.capture());

        Patron saved = captor.getValue();
        assertEquals("PAT-001", saved.getPatronId());
        assertEquals("John Doe", saved.getName());
        assertEquals(PatronStatus.ELIGIBLE, saved.getPatronStatus());
        assertTrue(saved.getIsEligible());
        assertFalse(saved.getIsDeleted());
        assertEquals("membership-service", saved.getCreatedBy());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void onPatronConfirmingEvent() {

        Patron existing = Patron.builder()
                .patronId("PAT-002")
                .name("Jane Smith")
                .email("jane@example.com")
                .patronStatus(PatronStatus.ELIGIBLE)
                .isDeleted(false)
                .build();

        when(patronRepository.findByPatronIdAndIsDeletedFalse("PAT-002"))
                .thenReturn(Optional.of(existing));

        PatronConfirmingEvent event = new PatronConfirmingEvent(
                "PAT-002",
                "ORD-789",
                false,
                PatronStatus.BORROWED,
                "Confirmed by admin",
                "admin-user",
                LocalDateTime.now()
        );



        patronProjection.on(event);

        verify(patronRepository).save(existing);
        assertEquals(PatronStatus.BORROWED, existing.getPatronStatus());
        assertFalse(existing.getIsEligible());
        assertEquals("admin-user", existing.getUpdatedBy());
        assertNotNull(existing.getUpdatedAt());
    }

    @Test
    void onPatronConfirmingEventThrowException() {

        when(patronRepository.findByPatronIdAndIsDeletedFalse("PAT-404"))
                .thenReturn(Optional.empty());

        PatronConfirmingEvent event = new PatronConfirmingEvent(
                "PAT-404",
                "ORD-404",
                false,
                PatronStatus.SUSPENDED,
                "Violation of borrowing policy",
                "admin-user",
                LocalDateTime.now()
        );



        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
            patronProjection.on(event);
        });

        ErrorDto error = ex.getError();

        assertEquals("PATRON_NOT_FOUND", error.getCode());
        assertEquals("No patron exists with the specified patronId", error.getMessage());
        assertEquals("PAT-404", error.getMetadata().get("patronId"));
        assertEquals(404, error.getStatus());
        assertEquals(Severity.CRITICAL, error.getSeverity());

    }

}