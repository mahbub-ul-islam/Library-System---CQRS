package org.example.membership_service.command.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.example.core_service.utility.snowflake.snowflake.SnowFlakeIdGenerator;
import org.example.membership_service.command.api.RegisterPatronRequest;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.example.membership_service.command.model.PatronLookup;
import org.example.membership_service.command.repository.PatronLookupRepository;
import org.example.membership_service.exception.DuplicateEmailException;
import org.example.membership_service.query.enums.PatronStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronServiceImpl
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class PatronServiceImpl implements PatronService{

    private final SnowFlakeIdGenerator snowFlakeIdGenerator;
    private final CommandGateway commandGateway;
    private final PatronLookupRepository patronLookupRepository;

    @Transactional
    public String registerPatron(RegisterPatronRequest request) {

        if (patronLookupRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        PatronLookup lookup = new PatronLookup(request.getEmail());
        patronLookupRepository.save(lookup);
        String patronId = "PAT-" + snowFlakeIdGenerator.generateId();

        RegisterPatronCommand command = RegisterPatronCommand.builder()
                .patronId(patronId)
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .patronStatus(PatronStatus.ELIGIBLE)
                .build();

        commandGateway.send(command);
        log.info("Dispatched RegisterPatronCommand for patron ID: {}", patronId);
        return patronId;
    }

}
