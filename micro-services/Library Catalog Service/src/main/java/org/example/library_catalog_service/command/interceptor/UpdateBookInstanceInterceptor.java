package org.example.library_catalog_service.command.interceptor;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.library_catalog_service.command.commands.BookInstanceBorrowingCommand;
import org.example.library_catalog_service.command.commands.BookInstanceReleaseCommand;
import org.example.library_catalog_service.command.commands.BookInstanceReservationCommand;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Library Catalog Service
 * File        : UpdateBookInstanceInterceptor
 */

@Slf4j
@Component
public class UpdateBookInstanceInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();
            LocalDateTime now = LocalDateTime.now();

            if (payload instanceof BookInstanceReservationCommand original) {

                BookInstanceReservationCommand enriched = BookInstanceReservationCommand.builder()
                        .instanceId(original.getInstanceId())
                        .status(original.getStatus())
                        .updatedAt(now)
                        .updatedBy(original.getUpdatedBy())
                        .build();

                log.info("📕 Enriched ReserveBookInstanceCommand with audit metadata: updatedBy={}, updatedAt={}", original.getUpdatedBy(), now);

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            if (payload instanceof BookInstanceBorrowingCommand original) {

                BookInstanceBorrowingCommand enriched = BookInstanceBorrowingCommand.builder()
                        .instanceId(original.getInstanceId())
                        .status(original.getStatus())
                        .borrowedBy(original.getBorrowedBy())
                        .borrowedAt(now)
                        .build();

                log.info("📗 Enriched BookInstanceBorrowingCommand with audit metadata: borrowedBy={}, borrowedAt={}", original.getBorrowedBy(), now);
                return GenericCommandMessage.asCommandMessage(enriched);
            }

            if (payload instanceof BookInstanceReleaseCommand original) {
                BookInstanceReleaseCommand enriched = BookInstanceReleaseCommand.builder()
                        .instanceId(original.getInstanceId())
                        .isbn(original.getIsbn())
                        .status(original.getStatus())
                        .releasedBy(original.getReleasedBy())
                        .releasedAt(now) // assuming releasedAt is a String
                        .build();

                log.info("📘 Enriched BookInstanceReleaseCommand with audit metadata: releasedBy={}, releasedAt={}", original.getReleasedBy(), now);
                return GenericCommandMessage.asCommandMessage(enriched);
            }


            return commandMessage;
        };
    }
}

