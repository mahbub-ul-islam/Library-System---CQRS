package org.example.membership_service.query.controller;

import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.service.PatronQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronQueryControllerTest
 */

class PatronQueryControllerTest {

    @Mock
    private PatronQueryService patronQueryService;

    @InjectMocks
    private PatronQueryController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllPatrons() {

        List<PatronResponse> mockResponse = List.of(
                new PatronResponse("PAT-001", "John Doe", "john@example.com", "123456789", PatronStatus.ELIGIBLE),
                new PatronResponse("PAT-002", "Jane Smith", "jane@example.com", "987654321", PatronStatus.BORROWED)
        );

        when(patronQueryService.getAllPatrons()).thenReturn(CompletableFuture.completedFuture(mockResponse));


        CompletableFuture<List<PatronResponse>> resultFuture = controller.getAllPatrons();
        List<PatronResponse> result = resultFuture.join();


        assertEquals(2, result.size());
        assertEquals("PAT-001", result.get(0).getPatronId());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals(PatronStatus.ELIGIBLE, result.get(0).getStatus());

        verify(patronQueryService).getAllPatrons();
    }

}