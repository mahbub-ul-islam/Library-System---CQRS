package org.example.membership_service.command.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : RegisterPatronRequest
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RegisterPatronRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private String phone;
}

