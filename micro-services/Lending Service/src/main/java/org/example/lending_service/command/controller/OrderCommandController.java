package org.example.lending_service.command.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.lending_service.command.api.CreateOrderRequest;
import org.example.lending_service.command.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderCommandController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Order Command API", description = "API for managing lending orders")
@RestController
@RequestMapping("/api/v1")
public class OrderCommandController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<String> createOrder(@Valid @RequestBody CreateOrderRequest request,
                                              BindingResult bindingResult) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body("Invalid order data: " + bindingResult.getAllErrors());
        }
        log.info("Received request to create lending order: {}", request);
        String result = orderService.createOrder(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}

