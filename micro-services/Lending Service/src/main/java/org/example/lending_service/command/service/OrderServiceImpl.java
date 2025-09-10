package org.example.lending_service.command.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.core_service.utility.snowflake.snowflake.SnowFlakeIdGenerator;
import org.example.lending_service.command.api.CreateOrderRequest;
import org.example.lending_service.command.commands.CreateOrderCommand;
import org.example.lending_service.query.enums.OrderStatus;
import org.springframework.stereotype.Service;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderServiceImpl
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final SnowFlakeIdGenerator snowFlakeIdGenerator;
    private final CommandGateway commandGateway;

    @Transactional
    public String createOrder(CreateOrderRequest request) {

        String orderId = "ORD-" + snowFlakeIdGenerator.generateId();

        CreateOrderCommand command = CreateOrderCommand.builder()
                .orderId(orderId)
                .patronId(request.getPatronId())
                .isbn(request.getIsbn())
                .status(OrderStatus.CREATED)
                .reason("New Order created.")
                .build();

        commandGateway.send(command);
        log.info("Dispatched CreateOrderCommand for order ID: {}", orderId);
        return orderId;
    }
}

