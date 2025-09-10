package org.example.core_service.utility.snowflake.snowflake.node_id_generation;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Created by  : Mahbub
 * Date        : 8/27/2025
 * Project     : Orders Service
 * File        : NodeIdService
 */

@Service
public class NodeIdService {

    private final NodeIdGenerator nodeIdGenerator;

    public NodeIdService(@Qualifier("registrationNodeIdGenerator") NodeIdGenerator defaultGenerator) {
        this.nodeIdGenerator = defaultGenerator;
    }

    public long getNodeId() {
        return nodeIdGenerator.generateNodeId();
    }

    public int getNodeIdDigits() {
        return nodeIdGenerator.getNodeIdDigits();
    }

    public String getNodeIdType() {
        return nodeIdGenerator.getNodeIdType();
    }
}
