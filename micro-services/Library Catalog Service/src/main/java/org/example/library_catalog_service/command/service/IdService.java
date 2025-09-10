package org.example.library_catalog_service.command.service;

import org.example.core_service.utility.snowflake.snowflake.SnowFlakeIdGenerator;
import org.springframework.stereotype.Service;

/**
 * Created by  : Mahbub
 * Date        : 9/5/2025
 * Project     : Library Catalog Service
 * File        : IdService
 */

@Service
public class IdService {

    private final SnowFlakeIdGenerator snowFlakeIdGenerator;

    public IdService(SnowFlakeIdGenerator snowFlakeIdGenerator) {
        this.snowFlakeIdGenerator = snowFlakeIdGenerator;
    }

    public String generateId() {
        return snowFlakeIdGenerator.generateId();
    }
}
