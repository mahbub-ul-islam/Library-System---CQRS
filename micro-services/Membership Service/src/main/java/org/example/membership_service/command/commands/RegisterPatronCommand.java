package org.example.membership_service.command.commands;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.example.membership_service.query.enums.PatronStatus;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : RegisterPatronCommand
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class RegisterPatronCommand {

    @TargetAggregateIdentifier
    private final String patronId;
    private final String name;
    private final String email;
    private final String phone;
    private PatronStatus patronStatus;

    private final LocalDateTime createdAt;
    private final String createdBy;
}
