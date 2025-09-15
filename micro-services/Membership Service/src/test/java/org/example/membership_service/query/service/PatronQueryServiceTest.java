package org.example.membership_service.query.service;

import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.queryhandling.QueryGateway;
import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.enums.PatronStatus;
import org.example.membership_service.query.query_object.GetAllPatronsQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronQueryServiceTest
 */

class PatronQueryServiceTest {

    @Mock
    private QueryGateway queryGateway;

    @InjectMocks
    private PatronQueryService patronQueryService;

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

        CompletableFuture<List<PatronResponse>> future = CompletableFuture.completedFuture(mockResponse);

        when(queryGateway.query(
                any(GetAllPatronsQuery.class),
                any(ResponseType.class)
        )).thenReturn(future);


        CompletableFuture<List<PatronResponse>> resultFuture = patronQueryService.getAllPatrons();
        List<PatronResponse> result = resultFuture.join();


        assertEquals(2, result.size());
        assertEquals("PAT-001", result.get(0).getPatronId());
        assertEquals(PatronStatus.ELIGIBLE, result.get(0).getStatus());

        verify(queryGateway).query(
                any(GetAllPatronsQuery.class),
                any(ResponseType.class)
        );
    }

}