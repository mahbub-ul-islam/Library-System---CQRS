package org.example.lending_service.command.api;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : CreateOrderRequest
 */

@Getter
@ToString
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank(message = "Patron ID must not be blank")
    private final String patronId;

    @NotBlank(message = "ISBN must not be blank")
    private final String isbn;
}

