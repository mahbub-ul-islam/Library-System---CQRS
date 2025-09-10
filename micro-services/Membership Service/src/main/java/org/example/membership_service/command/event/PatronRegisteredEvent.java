package org.example.membership_service.command.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.example.membership_service.query.enums.PatronStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronRegisteredEvent
 */

@AllArgsConstructor
@Data
@Builder
public class PatronRegisteredEvent {

    private String patronId;
    private String name;
    private String email;
    private String phone;
    private PatronStatus patronStatus;

    private final LocalDateTime createdAt;
    private final String createdBy;
}

