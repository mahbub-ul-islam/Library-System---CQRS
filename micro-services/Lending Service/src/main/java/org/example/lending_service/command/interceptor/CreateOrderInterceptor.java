package org.example.lending_service.command.interceptor;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.lending_service.command.commands.CreateOrderCommand;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Lending Service
 * File        : CreateOrderInterceptor
 */

@Slf4j
@Component
public class CreateOrderInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();

            if (payload instanceof CreateOrderCommand original) {
                String userId = getCurrentUserId();
                LocalDateTime now = LocalDateTime.now();

                log.debug("Intercepting CreateOrderCommand: patronId={}, isbn={}", original.getPatronId(), original.getIsbn());

                CreateOrderCommand enriched = CreateOrderCommand.builder()
                        .orderId(original.getOrderId())
                        .patronId(original.getPatronId())
                        .isbn(original.getIsbn())
                        .status(original.getStatus())
                        .createdBy(userId)
                        .createdAt(now)
                        .build();

                log.info("Enriched CreateOrderCommand with audit metadata: createdBy={}, createdAt={}", userId, now);

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            return commandMessage;
        };
    }

    private String getCurrentUserId() {
        return "system";
    }
}

