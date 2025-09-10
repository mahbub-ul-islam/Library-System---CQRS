package org.example.membership_service.query.projection;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.example.core_service.domainexception.ResourceNotFoundException;
import org.example.membership_service.command.event.PatronConfirmingEvent;
import org.example.membership_service.command.event.PatronRegisteredEvent;
import org.example.membership_service.query.model.Patron;
import org.example.membership_service.query.repository.PatronRepository;
import org.springframework.stereotype.Component;

/**
 * Created by  : Mahbub
 * Date        : 9/9/2025
 * Project     : Membership Service
 * File        : PatronProjection
 */

@Slf4j
@Component
@RequiredArgsConstructor
public class PatronProjection {

    private final PatronRepository patronRepository;

    @EventHandler
    public void on(PatronRegisteredEvent event) {
        Patron patron = new Patron();
        patron.setPatronId(event.getPatronId());
        patron.setName(event.getName());
        patron.setEmail(event.getEmail());
        patron.setPhone(event.getPhone());
        patron.setPatronStatus(event.getPatronStatus());

        patron.setIsEligible(true);
        patron.setIsDeleted(false);

        patron.setCreatedAt(event.getCreatedAt());
        patron.setCreatedBy(event.getCreatedBy());

        patronRepository.save(patron);
        log.info("📘 Patron created with ID: {}", event.getPatronId());
    }

    @EventHandler
    public void on(PatronConfirmingEvent event) {
        Patron patron = patronRepository.findByPatronIdAndIsDeletedFalse(event.getPatronId())
                .orElseThrow(() -> {
                    log.warn("❌ Patron not found or marked as deleted: {}", event.getPatronId());
                    return new ResourceNotFoundException("Patron", "patronId", event.getPatronId());
                });


        patron.setPatronStatus(event.getPatronStatus());
        patron.setIsEligible(event.getIsEligible());
        patron.setUpdatedBy(event.getRequestedBy());
        patron.setUpdatedAt(event.getRequestedAt());

        patronRepository.save(patron);
        log.info("🔄 Patron confirmation event applied for patronId={}, orderId={}, status={}, eligible={}",
                event.getPatronId(), event.getOrderId(), event.getPatronStatus(), event.getIsEligible());
    }
}
