package org.example.core_service.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

/**
 * Created by  : Mahbub
 * Date        : 9/10/2025
 * Project     : Core Service
 * File        : BookInstanceReservedEvent
 */

@Getter
@ToString
@AllArgsConstructor
public class BookInstanceReservedEvent {

    private final String orderId;
    private final String isbn;
    private final String bookInstanceId;
    private final String reservedBy;
}
