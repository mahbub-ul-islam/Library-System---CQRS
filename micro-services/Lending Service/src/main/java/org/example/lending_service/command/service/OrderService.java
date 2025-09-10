package org.example.lending_service.command.service;

import org.example.lending_service.command.api.CreateOrderRequest;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : OrderService
 */

public interface OrderService {

    String createOrder(CreateOrderRequest request);
}

