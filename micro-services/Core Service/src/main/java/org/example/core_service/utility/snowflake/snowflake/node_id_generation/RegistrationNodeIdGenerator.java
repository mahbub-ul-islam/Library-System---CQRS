package org.example.core_service.utility.snowflake.snowflake.node_id_generation;

import com.netflix.appinfo.ApplicationInfoManager;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import com.netflix.discovery.shared.Application;
import com.netflix.discovery.shared.Applications;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Created by  : Mahbub
 * Date        : 8/27/2025
 * Project     : Orders Service
 * File        : RegistrationNodeIdGenerator
 */

@Slf4j
@Primary
@Component("registrationNodeIdGenerator")
public class RegistrationNodeIdGenerator implements NodeIdGenerator, SmartLifecycle {

    // Log messages with icons for better visual tracing in logs
    private static final String LOG_INIT = "🎯 Node ID initialized to: {} using {} strategy. Instance Info: {}";
    private static final String LOG_START = "🚀 Starting Eureka node ID initialization for {}...";
    private static final String LOG_ATTEMPT = "🕐 Attempt {}/{}: Checking Eureka for {} instances";
    private static final String LOG_APPS_NULL = "📭 Eureka applications not available yet";
    private static final String LOG_SERVICE_NULL = "📭 {} application not found in Eureka registry";
    private static final String LOG_NO_INSTANCES = "📭 No instances found for {}";
    private static final String LOG_FOUND_INSTANCES = "📋 Found {} {} instances:";
    private static final String LOG_INSTANCE_DETAIL = "   - {} (Status: {})";
    private static final String LOG_LOOKING_SELF = "🔍 Looking for current instance: {}";
    private static final String LOG_SELF_NOT_FOUND = "❌ Current instance not found in Eureka registry";
    private static final String LOG_ASSIGNED_ID = "✅ Assigned sequential node ID: {} (Position {}/{})";
    private static final String LOG_WAITING = "⏳ Waiting... ({}/{} - {}% complete)";
    private static final String LOG_FALLBACK = "🚨 Using random fallback node ID due to Eureka unavailability";
    private static final String LOG_ERROR_ATTEMPT = "⚠️ Error in attempt {}: {}";
    private static final String NODE_ID_VALIDATION_ERROR = "Node ID must be between 0 and %d, but got: %d";

    // Configuration constants
    private static final int NODE_ID_BITS = 5;
    private static final long MAX_NODE_ID = (1L << NODE_ID_BITS) - 1;
    private static final String NODE_TYPE = "EUREKA";

    @Value("${spring.application.name}")
    private String serviceName;

    private final Registration registration;
    private final EurekaClient eurekaClient;
    private final ApplicationInfoManager applicationInfoManager;
    private final AtomicLong nodeId = new AtomicLong(-1); // -1 indicates uninitialized state
    private volatile boolean running = false;

    @Autowired
    public RegistrationNodeIdGenerator(@Nullable @Qualifier("eurekaRegistration") Registration registration,
                                       EurekaClient eurekaClient,
                                       ApplicationInfoManager applicationInfoManager) {
        this.registration = registration;
        this.eurekaClient = eurekaClient;
        this.applicationInfoManager = applicationInfoManager;

        // If there's no Eureka registration (e.g., in a test profile), fallback immediately.
        if (registration == null) {
            long randomId = fallbackToRandomId();
            nodeId.set(randomId);
            log.info(LOG_INIT, randomId, NODE_TYPE, "No Eureka registration");
        }
    }

    @Override
    public void start() {
        this.running = true;
        // Start the initialization process in a background thread if Eureka is enabled
        if (registration != null) {
            new Thread(this::initializeNodeId, "node-id-initializer").start();
        }
    }

    /**
     * Main initialization method run in a separate thread.
     * Orchestrates the process of obtaining a node ID from Eureka or falling back.
     */
    private void initializeNodeId() {
        log.info(LOG_START, serviceName);
        try {
            long sequentialId = generateSequentialNodeId();
            nodeId.set(sequentialId);
            log.info(LOG_INIT, sequentialId, getNodeIdType(), getInstanceInfo());
        } catch (Exception e) {
            log.error("Failed to initialize node ID after all retries", e);
            long fallbackId = fallbackToRandomId();
            nodeId.set(fallbackId);
            log.warn("Using fallback node ID: {}", fallbackId);
        }
    }

    /**
     * The core retry logic for obtaining a sequential node ID based on instance registration order in Eureka.
     * Performs up to 36 attempts (3 minutes) with waiting and progress logging between each try.
     *
     * @return the sequentially assigned node ID
     * @throws IllegalStateException if all attempts are exhausted without success
     */
    private long generateSequentialNodeId() {
        int maxAttempts = 36; // 36 attempts * 5s delay = 3 minutes total
        int attempt = 0;

        while (attempt < maxAttempts) {
            try {
                log.info(LOG_ATTEMPT, attempt + 1, maxAttempts, serviceName);

                // --- Check 1: Eureka Client and Application Readiness ---
                Applications apps = eurekaClient.getApplications();
                if (apps == null) {
                    log.info(LOG_APPS_NULL);
                    sleepWithProgress(attempt, maxAttempts, 5000);
                    attempt++;
                    continue; // Eureka registry is not available yet, try again.
                }

                Application serviceApp = apps.getRegisteredApplications(serviceName);
                if (serviceApp == null) {
                    log.info(LOG_SERVICE_NULL, serviceName);
                    sleepWithProgress(attempt, maxAttempts, 5000);
                    attempt++;
                    continue; // This service is not registered with Eureka yet, try again.
                }
                // --- End Check 1 ---

                // --- Check 2: Get Service Instances ---
                List<InstanceInfo> allInstances = serviceApp.getInstances();
                if (allInstances == null || allInstances.isEmpty()) {
                    log.info(LOG_NO_INSTANCES, serviceName);
                    sleepWithProgress(attempt, maxAttempts, 5000);
                    attempt++;
                    continue; // No running instances found for the service, try again.
                }
                // --- End Check 2 ---

                // --- Check 3: Find Current Instance in the Registry ---
                String currentInstanceId = applicationInfoManager.getInfo().getId();
                log.info(LOG_LOOKING_SELF, currentInstanceId);

                boolean selfFound = allInstances.stream()
                        .anyMatch(instance -> instance.getInstanceId().equals(currentInstanceId));

                if (!selfFound) {
                    log.info(LOG_SELF_NOT_FOUND);
                    sleepWithProgress(attempt, maxAttempts, 5000);
                    attempt++;
                    continue; // This instance isn't visible in Eureka yet, try again.
                }
                // --- End Check 3 ---

                // --- SUCCESS: All checks passed, assign a sequential ID ---
                log.info(LOG_FOUND_INSTANCES, allInstances.size(), serviceName);
                allInstances.forEach(instance ->
                        log.info(LOG_INSTANCE_DETAIL, instance.getInstanceId(), instance.getStatus()));

                // Sort instances lexically by their ID to ensure consistent ordering across all nodes
                allInstances.sort(Comparator.comparing(InstanceInfo::getInstanceId));

                // Find the position of the current instance in the sorted list; this is its node ID.
                for (int i = 0; i < allInstances.size(); i++) {
                    if (allInstances.get(i).getInstanceId().equals(currentInstanceId)) {
                        long assignedId = i;
                        log.info(LOG_ASSIGNED_ID, assignedId, i + 1, allInstances.size());
                        validateNodeId(assignedId); // Ensure the assigned ID is within valid range
                        return assignedId; // Exit the method successfully with the assigned ID.
                    }
                }
                // This line should theoretically never be reached if selfFound is true.
                throw new IllegalStateException("Current instance was found but not in the sorted list.");

            } catch (Exception e) {
                // Catch any unexpected exceptions (e.g., network issues, NPE) to continue retrying.
                log.warn(LOG_ERROR_ATTEMPT, attempt + 1, e.getMessage());
                sleepWithProgress(attempt, maxAttempts, 5000);
                attempt++;
            }
        }
        // --- FAILURE: All attempts exhausted ---
        throw new IllegalStateException("Failed to obtain sequential node ID from Eureka after 3 minutes. " +
                "Eureka registration may have issues. Current instance: " +
                applicationInfoManager.getInfo().getId());
    }

    /**
     * Sleeps for a specified time, logging the current progress of the retry loop.
     *
     * @param attempt      the current attempt number
     * @param maxAttempts  the total number of attempts allowed
     * @param millis       the time to sleep in milliseconds
     */
    private void sleepWithProgress(int attempt, int maxAttempts, long millis) {
        try {
            int progressPercentage = (attempt * 100) / maxAttempts;
            log.info(LOG_WAITING, attempt + 1, maxAttempts, progressPercentage);
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Node ID initialization wait was interrupted", e);
        }
    }

    /**
     * Fallback method that generates a random node ID within the valid range.
     * Used when Eureka is disabled or when all retry attempts fail.
     *
     * @return a randomly generated node ID
     */
    private long fallbackToRandomId() {
        log.error(LOG_FALLBACK);
        long randomId = ThreadLocalRandom.current().nextLong(0, MAX_NODE_ID + 1);
        validateNodeId(randomId);
        return randomId;
    }

    @Override
    public long generateNodeId() {
        long currentId = nodeId.get();
        if (currentId == -1) {
            throw new IllegalStateException("Node ID not initialized yet. Eureka registration in progress.");
        }
        return currentId;
    }

    /**
     * Validates that a node ID is within the acceptable range (0 to MAX_NODE_ID).
     *
     * @param nodeIdToValidate the ID to validate
     * @throws IllegalArgumentException if the ID is out of bounds
     */
    private void validateNodeId(long nodeIdToValidate) {
        if (nodeIdToValidate < 0 || nodeIdToValidate > MAX_NODE_ID) {
            String errorMsg = String.format(NODE_ID_VALIDATION_ERROR, MAX_NODE_ID, nodeIdToValidate);
            log.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
    }

    @Override
    public String getNodeIdType() {
        return NODE_TYPE;
    }

    @Override
    public String getInstanceInfo() {
        if (registration != null) {
            return registration.getInstanceId() + " [Host: " + registration.getHost() + ", Port: " + registration.getPort() + "]";
        }
        return "No registration info available";
    }

    @Override
    public int getNodeIdDigits() {
        return Math.max(2, String.valueOf(MAX_NODE_ID).length());
    }

    @Override
    public void stop() {
        this.running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}