package org.example.membership_service.command.controller;

import org.example.membership_service.command.api.RegisterPatronRequest;
import org.example.membership_service.command.service.PatronService;
import org.example.membership_service.exception.DuplicateEmailException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Created by  : Mahbub
 * Date        : 9/16/2025
 * Project     : Membership Service
 * File        : PatronCommandControllerTest
 */

class PatronCommandControllerTest {

    @Mock
    private PatronService patronService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PatronCommandController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerPatronPassed() throws Exception {

        RegisterPatronRequest request = new RegisterPatronRequest();
        request.setName("John Doe");
        request.setEmail("john@example.com");
        request.setPhone("123456789");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(patronService.registerPatron(request)).thenReturn("PAT-123456");

        ResponseEntity<String> response = controller.registerPatron(request, bindingResult);

        assertEquals(201, response.getStatusCodeValue());
        assertEquals("PAT-123456", response.getBody());
    }

    @Test
    void registerPatronValidationFails() throws Exception {

        RegisterPatronRequest request = new RegisterPatronRequest();
        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getAllErrors()).thenReturn(List.of(new ObjectError("email", "Invalid email")));

        ResponseEntity<String> response = controller.registerPatron(request, bindingResult);

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Invalid patron data"));
    }

    @Test
    void registerPatronThrowException() throws Exception {

        RegisterPatronRequest request = new RegisterPatronRequest();
        request.setEmail("duplicate@example.com");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(patronService.registerPatron(request)).thenThrow(new DuplicateEmailException("duplicate@example.com"));

        assertThrows(DuplicateEmailException.class, () ->
                controller.registerPatron(request, bindingResult)
        );
    }
}

