package org.example.library_catalog_service.command.interceptor;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.library_catalog_service.command.commands.BookReservationCommand;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : UpdateBookInterceptor
 */

@Slf4j
@Component
public class UpdateBookInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();

            if (payload instanceof BookReservationCommand original) {
                LocalDateTime now = LocalDateTime.now();

                BookReservationCommand enriched = BookReservationCommand.builder()
                        .isbn(original.getIsbn())
                        .delta(original.getDelta())
                        .updatedAt(now)
                        .updatedBy(original.getUpdatedBy())
                        .build();

                log.info("🛠️ Enriched UpdateBookQuantityCommand with audit metadata: updatedBy={}, updatedAt={}", original.getUpdatedBy(), now);

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            return commandMessage;
        };

    }
}

