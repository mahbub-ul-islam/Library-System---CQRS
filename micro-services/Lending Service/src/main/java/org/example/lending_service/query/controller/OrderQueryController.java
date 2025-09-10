package org.example.lending_service.query.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.lending_service.query.api.OrderResponse;
import org.example.lending_service.query.service.OrderQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderQueryController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Order Query API", description = "API for retrieving lending orders from the library system")
@RestController
@RequestMapping("/api/v1")
public class OrderQueryController {

    private final OrderQueryService orderQueryService;

    @GetMapping("/orders")
    public CompletableFuture<List<OrderResponse>> getAllOrders() {
        log.info("Received request to get all orders");
        return orderQueryService.getAllOrders();
    }
}

