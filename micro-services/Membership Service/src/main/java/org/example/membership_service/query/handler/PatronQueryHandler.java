package org.example.membership_service.query.handler;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.example.membership_service.query.api.PatronResponse;
import org.example.membership_service.query.query_object.GetAllPatronsQuery;
import org.example.membership_service.query.repository.PatronRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronQueryHandler
 */

@Component
@RequiredArgsConstructor
public class PatronQueryHandler {

    private final PatronRepository patronRepository;

    @QueryHandler
    public List<PatronResponse> handle(GetAllPatronsQuery query) {
        return patronRepository.findByIsDeletedFalse().stream()
                .map(patron -> new PatronResponse(
                        patron.getPatronId(),
                        patron.getName(),
                        patron.getEmail(),
                        patron.getPhone(),
                        patron.getPatronStatus()
                ))
                .collect(Collectors.toList());
    }

}
