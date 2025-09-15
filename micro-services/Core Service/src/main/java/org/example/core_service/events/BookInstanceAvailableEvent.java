package org.example.core_service.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Created by  : Mahbub
 * Date        : 9/15/2025
 * Project     : Core Service
 * File        : BookInstanceReleasedEvent
 */

@Getter
@ToString
@Builder
@AllArgsConstructor
public class BookInstanceAvailableEvent {

    private final String orderId;
    private final String bookInstanceId;

    private final String reason;
    private final String releasedBy;
    private final LocalDateTime releasedAt;
}
