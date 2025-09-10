package org.example.membership_service.command.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.membership_service.command.api.RegisterPatronRequest;
import org.example.membership_service.command.service.PatronService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronCommandController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Patron Command API", description = "API for managing library patrons")
@RestController
@RequestMapping("/api/v1")
public class PatronCommandController {

    private final PatronService patronService;

    @PostMapping("/patrons")
    public ResponseEntity<String> registerPatron(@Valid @RequestBody RegisterPatronRequest request,
                                                 BindingResult bindingResult) throws Exception {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body("Invalid patron data: " + bindingResult.getAllErrors());
        }
        log.info("Received request to register patron: {}", request);
        String result = patronService.registerPatron(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}

