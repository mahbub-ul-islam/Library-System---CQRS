package org.example.membership_service.command.interceptor;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : RegisterPatronInterceptor
 */

@Slf4j
@Component
public class RegisterPatronInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();
            LocalDateTime now = LocalDateTime.now();

            if (payload instanceof RegisterPatronCommand original) {
                String userId = getCurrentUserId();

                log.debug("Intercepting RegisterPatronCommand: name={}, email={}, phone={}",
                        original.getName(), original.getEmail(), original.getPhone());

                RegisterPatronCommand enriched = RegisterPatronCommand.builder()
                        .patronId(original.getPatronId())
                        .name(original.getName())
                        .email(original.getEmail())
                        .phone(original.getPhone())
                        .patronStatus(original.getPatronStatus())
                        .createdBy(userId)
                        .createdAt(now)
                        .build();

                log.info("Enriched RegisterPatronCommand with audit metadata: createdBy={}, createdAt={}", userId, now);

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            if (payload instanceof PatronConfirmedCommand original) {
                String userId = getCurrentUserId();

                log.debug("Intercepting PatronConfirmedCommand for patronId={}",
                        original.getPatronId());

                PatronConfirmedCommand enriched = PatronConfirmedCommand.builder()
                        .patronId(original.getPatronId())
                        .orderId(original.getOrderId())
                        .patronStatus(original.getPatronStatus())
                        .isEligible(original.getIsEligible())
                        .reason(original.getReason())
                        .requestedBy(original.getRequestedBy())
                        .requestedAt(now)
                        .build();

                log.info("Enriched PatronConfirmedCommand with audit metadata: requestedBy={}, requestedAt={}", userId, now);
                return GenericCommandMessage.asCommandMessage(enriched);
            }


            return commandMessage;
        };
    }

    private String getCurrentUserId() {
        return "membership-service";
    }
}

