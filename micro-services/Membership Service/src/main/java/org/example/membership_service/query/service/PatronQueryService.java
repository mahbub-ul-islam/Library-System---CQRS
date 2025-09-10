package org.example.membership_service.query.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.query_object.GetAllPatronsQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronQueryService
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class PatronQueryService {

    private final QueryGateway queryGateway;

    public CompletableFuture<List<PatronResponse>> getAllPatrons() {
        log.info("Querying all patrons");
        return queryGateway.query(
                new GetAllPatronsQuery(),
                ResponseTypes.multipleInstancesOf(PatronResponse.class)
        );
    }

}
