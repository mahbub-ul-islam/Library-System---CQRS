package org.example.lending_service.query.handler;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.example.lending_service.query.api.OrderResponse;
import org.example.lending_service.query.query_object.GetAllOrdersQuery;
import org.example.lending_service.query.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderQueryHandler
 */

@Component
@RequiredArgsConstructor
public class OrderQueryHandler {

    private final OrderRepository orderRepository;

    @QueryHandler
    public List<OrderResponse> handle(GetAllOrdersQuery query) {
        return orderRepository.findByIsDeletedFalse().stream()
                .map(order -> new OrderResponse(
                        order.getOrderId(),
                        order.getPatronId(),
                        order.getIsbn(),
                        order.getBookInstanceId(),
                        order.getStatus()
                ))
                .collect(Collectors.toList());
    }
}

