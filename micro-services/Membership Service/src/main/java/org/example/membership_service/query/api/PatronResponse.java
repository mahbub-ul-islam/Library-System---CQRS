package org.example.membership_service.query.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.membership_service.query.enums.PatronStatus;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronResponse
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatronResponse {

    private String patronId;
    private String name;
    private String email;
    private String phone;
    private PatronStatus status;
}
