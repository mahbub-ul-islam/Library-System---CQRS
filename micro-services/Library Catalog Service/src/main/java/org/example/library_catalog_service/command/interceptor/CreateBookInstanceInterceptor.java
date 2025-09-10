package org.example.library_catalog_service.command.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.library_catalog_service.command.commands.CreateBookInstanceCommand;
import org.springframework.stereotype.Component;

import javax.annotation.Nonnull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Library Catalog Service
 * File        : CreateBookInstanceInterceptor
 */

@Slf4j
@Component
public class CreateBookInstanceInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();

            if (payload instanceof CreateBookInstanceCommand original) {
                String userId = getCurrentUserId();
                LocalDateTime now = LocalDateTime.now();

                log.debug("Intercepting CreateBookInstanceCommand: instanceId={}, isbn={}, status={}",
                        original.getInstanceId(), original.getIsbn(), original.getStatus());

                CreateBookInstanceCommand enriched = CreateBookInstanceCommand.builder()
                        .instanceId(original.getInstanceId())
                        .isbn(original.getIsbn())
                        .status(original.getStatus())
                        .createdAt(now)
                        .createdBy(userId)
                        .build();

                log.info("Enriched CreateBookInstanceCommand with audit metadata: createdBy={}, createdAt={}", userId, now);

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            return commandMessage;
        };
    }

    private String getCurrentUserId() {
        return "system";
    }
}
