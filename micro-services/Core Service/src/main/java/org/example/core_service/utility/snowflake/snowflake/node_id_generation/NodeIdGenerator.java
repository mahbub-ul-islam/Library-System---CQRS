package org.example.core_service.utility.snowflake.snowflake.node_id_generation;

/**
 * Created by  : Mahbub
 * Date        : 8/27/2025
 * Project     : Orders Service
 * File        : NodeIdGenerator
 */

public interface NodeIdGenerator {

    long generateNodeId();
    String getNodeIdType();
    String getInstanceInfo();
    int getNodeIdDigits();
}
