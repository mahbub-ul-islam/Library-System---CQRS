package org.example.membership_service.command.interceptor;

import org.axonframework.commandhandling.CommandMessage;
import org.axonframework.commandhandling.GenericCommandMessage;
import org.example.membership_service.command.commands.PatronConfirmedCommand;
import org.example.membership_service.command.commands.RegisterPatronCommand;
import org.example.membership_service.query.enums.PatronStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : RegisterPatronInterceptorTest
 */

class RegisterPatronInterceptorTest {

    private final RegisterPatronInterceptor interceptor = new RegisterPatronInterceptor();

    @Test
    void enrichingRegisterPatronCommand() {

        RegisterPatronCommand original = RegisterPatronCommand.builder()
                .patronId("PAT-001")
                .name("John Doe")
                .email("john@example.com")
                .phone("123456789")
                .patronStatus(PatronStatus.ELIGIBLE)
                .build();

        CommandMessage<?> message = GenericCommandMessage.asCommandMessage(original);
        BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handler = interceptor.handle(List.of(message));

        CommandMessage<?> enrichedMessage = handler.apply(0, message);
        Object payload = enrichedMessage.getPayload();


        assertInstanceOf(RegisterPatronCommand.class, payload);
        RegisterPatronCommand enriched = (RegisterPatronCommand) payload;

        assertEquals("PAT-001", enriched.getPatronId());
        assertEquals("membership-service", enriched.getCreatedBy());
        assertNotNull(enriched.getCreatedAt());
    }

    @Test
    void enrichingPatronConfirmedCommand() {

        PatronConfirmedCommand original = PatronConfirmedCommand.builder()
                .patronId("PAT-002")
                .orderId("ORD-789")
                .patronStatus(PatronStatus.BORROWED)
                .isEligible(false)
                .reason("Confirmed by admin")
                .requestedBy("admin-user")
                .build();

        CommandMessage<?> message = GenericCommandMessage.asCommandMessage(original);
        BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handler = interceptor.handle(List.of(message));

        CommandMessage<?> enrichedMessage = handler.apply(0, message);
        Object payload = enrichedMessage.getPayload();


        assertInstanceOf(PatronConfirmedCommand.class, payload);
        PatronConfirmedCommand enriched = (PatronConfirmedCommand) payload;

        assertEquals("PAT-002", enriched.getPatronId());
        assertEquals("ORD-789", enriched.getOrderId());
        assertEquals("admin-user", enriched.getRequestedBy());
        assertNotNull(enriched.getRequestedAt());
    }

    @Test
    void otherCommandUnchanged() {

        DummyCommand original = new DummyCommand("test");
        CommandMessage<?> message = GenericCommandMessage.asCommandMessage(original);
        BiFunction<Integer, CommandMessage<?>, CommandMessage<?>> handler = interceptor.handle(List.of(message));

        CommandMessage<?> result = handler.apply(0, message);

        assertSame(message, result);
    }


    private record DummyCommand(String value) {}

}
