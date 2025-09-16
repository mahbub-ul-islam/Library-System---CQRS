package org.example.core_service.utility.snowflake.snowflake;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by  : Mahbub
 * Date        : 8/27/2025
 * Project     : Orders Service
 * File        : OrderController
 */

//@RestController
//@RequestMapping("/snowflake")
//public class SnowflakeIDGeneratorController {
//
//    private final SnowFlakeIdGenerator idGenerator;
//
//    public SnowflakeIDGeneratorController(SnowFlakeIdGenerator idGenerator) {
//        this.idGenerator = idGenerator;
//    }
//
//    @PostMapping
//    public String createOrder() {
//        String orderId = idGenerator.generateId();
//        // Logic to create order with the generated orderId
//        return "Order created with ID: " + orderId;
//    }
//}
