package org.example.lending_service.command.interceptor;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.axonframework.messaging.MessageDispatchInterceptor;
import org.example.lending_service.command.commands.LendingCompletedCommand;
import org.example.lending_service.command.commands.MembershipConfirmedCommand;
import org.example.lending_service.command.commands.OrderBookInstanceReservedCommand;
import org.example.lending_service.command.commands.OrderFailedCommand;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Lending Service
 * File        : OrderAuditInterceptor
 */

@Slf4j
@Component
public class OrderAuditInterceptor implements MessageDispatchInterceptor<CommandMessage<?>> {

    @Nonnull
    @Override
    public BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handle(@Nonnull List<? extends CommandMessage<?>> messages) {
        return (index, commandMessage) -> {
            Object payload = commandMessage.getPayload();
            LocalDateTime now = LocalDateTime.now();

            if (payload instanceof OrderBookInstanceReservedCommand original) {
                log.info("🕒 Enriching OrderBookInstanceReservedCommand at {} ", now);

                OrderBookInstanceReservedCommand enriched = OrderBookInstanceReservedCommand.builder()
                        .orderId(original.getOrderId())
                        .bookInstanceId(original.getBookInstanceId())
                        .isbn(original.getIsbn())
                        .status(original.getStatus())
                        .reason(original.getReason())
                        .reservedBy(original.getReservedBy())
                        .reservedAt(now)
                        .build();

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            if (payload instanceof MembershipConfirmedCommand original) {
                log.info("🕒 Enriching MembershipConfirmedCommand at {}", now);

                MembershipConfirmedCommand enriched = MembershipConfirmedCommand.builder()
                        .orderId(original.getOrderId())
                        .patronId(original.getPatronId())
                        .orderStatus(original.getOrderStatus())
                        .reason(original.getReason())
                        .confirmedBy(original.getConfirmedBy())
                        .confirmedAt(now)
                        .build();

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            if (payload instanceof LendingCompletedCommand original) {
                log.info("🕒 Enriching OrderBorrowedCommand at {}", now);

                LendingCompletedCommand enriched = LendingCompletedCommand .builder()
                        .orderId(original.getOrderId())
                        .reason(original.getReason())
                        .completedBy(original.getCompletedBy())
                        .completedAt(now)
                        .build();

                return GenericCommandMessage.asCommandMessage(enriched);
            }


            if (payload instanceof OrderFailedCommand original) {
                log.info("🕒 Enriching OrderFailedCommand at {}", now);

                OrderFailedCommand enriched = OrderFailedCommand .builder()
                        .orderId(original.getOrderId())
                        .status(original.getStatus())
                        .reason(original.getReason())
                        .failedBy(original.getFailedBy())
                        .failedAt(now)
                        .build();

                return GenericCommandMessage.asCommandMessage(enriched);
            }

            return commandMessage;
        };
    }
}

