package org.example.membership_service.query.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.service.PatronQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronQueryController
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "Patron Query API", description = "API for retrieving patrons from the library system")
@RestController
@RequestMapping("/api/v1")
public class PatronQueryController {

    private final PatronQueryService patronQueryService;

    @GetMapping("/patrons")
    public CompletableFuture<List<PatronResponse>> getAllPatrons() {
        log.info("Received request to get all patrons");
        return patronQueryService.getAllPatrons();
    }

}
