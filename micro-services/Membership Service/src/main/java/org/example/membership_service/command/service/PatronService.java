package org.example.membership_service.command.service;

import org.example.membership_service.command.api.RegisterPatronRequest;

/**
 * Created by  : Mahbub
 * Date        : 9/8/2025
 * Project     : Membership Service
 * File        : PatronService
 */

public interface PatronService {

    String registerPatron(RegisterPatronRequest request);
}
