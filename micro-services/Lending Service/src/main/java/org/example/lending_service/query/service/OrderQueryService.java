package org.example.lending_service.query.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.example.lending_service.query.api.OrderResponse;
import org.example.lending_service.query.query_object.GetAllOrdersQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderQueryService
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final QueryGateway queryGateway;

    public CompletableFuture<List<OrderResponse>> getAllOrders() {
        log.info("Querying all orders");
        return queryGateway.query(
                new GetAllOrdersQuery(),
                ResponseTypes.multipleInstancesOf(OrderResponse.class)
        );
    }
}

