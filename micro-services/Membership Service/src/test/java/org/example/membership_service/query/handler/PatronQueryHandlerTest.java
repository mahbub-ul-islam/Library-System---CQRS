package org.example.membership_service.query.handler;

import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.model.Patron;
import org.example.membership_service.query.query_object.GetAllPatronsQuery;
import org.example.membership_service.query.repository.PatronRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronQueryHandlerTest
 */

class PatronQueryHandlerTest {

    @Mock
    private PatronRepository patronRepository;

    @InjectMocks
    private PatronQueryHandler handler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void handleGetAllPatronsQuery() {

        Patron patron1 = Patron.builder()
                .patronId("PAT-001")
                .name("John Doe")
                .email("john@example.com")
                .phone("123456789")
                .patronStatus(PatronStatus.ELIGIBLE)
                .isDeleted(false)
                .build();

        Patron patron2 = Patron.builder()
                .patronId("PAT-002")
                .name("Jane Smith")
                .email("jane@example.com")
                .phone("987654321")
                .patronStatus(PatronStatus.BORROWED)
                .isDeleted(false)
                .build();

        when(patronRepository.findByIsDeletedFalse()).thenReturn(List.of(patron1, patron2));


        List<PatronResponse> result = handler.handle(new GetAllPatronsQuery());


        assertEquals(2, result.size());

        PatronResponse first = result.get(0);
        assertEquals("PAT-001", first.getPatronId());
        assertEquals("John Doe", first.getName());
        assertEquals(PatronStatus.ELIGIBLE, first.getStatus());

        PatronResponse second = result.get(1);
        assertEquals("PAT-002", second.getPatronId());
        assertEquals("Jane Smith", second.getName());
        assertEquals(PatronStatus.BORROWED, second.getStatus());

        verify(patronRepository).findByIsDeletedFalse();
    }


}