package org.example.core_service.utility.snowflake.snowflake;

import lombok.extern.slf4j.Slf4j;
import org.example.core_service.utility.snowflake.snowflake.node_id_generation.NodeIdService;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Created by  : Mahbub
 * Date        : 8/27/2025
 * Project     : Orders Service
 * File        : SnowFlakeIdGenerator
 */
@Slf4j
@Component
public class SnowFlakeIdGenerator {

    // Log messages with icons for visual tracing
    private static final String INIT_LOG = "✅ Snowflake ID Generator initialized with node ID: {}";
    private static final String CLOCK_DRIFT_WARN = "⏪ Clock moved backwards by {}ms. Waiting for clock to catch up...";
    private static final String CLOCK_RECOVERY_LOG = "⏩ Clock drift recovery completed";
    private static final String SEQUENCE_EXHAUSTED_DEBUG = "🔢 Sequence exhausted for millisecond {}. Waiting for next millisecond...";
    private static final String WAIT_DURATION_DEBUG = "⏱️ Waited {}ns for next millisecond";

    // Error messages with icons
    private static final String SIGNIFICANT_CLOCK_DRIFT_ERROR = "🚨 Significant clock drift detected: %dms. Maximum allowed: %dms";
    private static final String CLOCK_STILL_BACKWARDS_ERROR = "❌ Clock still backwards after handling. Drift: %dms";
    private static final String CLOCK_DRIFT_INTERRUPTED_ERROR = "⚠️ Clock drift handling interrupted";
    private static final String WAIT_INTERRUPTED_ERROR = "⚠️ Wait for next millisecond interrupted";

    private static final int SEQUENCE_BITS = 4;                    // 16 sequences per ms per node (0-15)
    private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;
    private static final int SEQUENCE_DIGITS = Math.max(2, String.valueOf(MAX_SEQUENCE).length());

    private static final long MAX_CLOCK_DRIFT_MS = TimeUnit.SECONDS.toMillis(10);  // Allow 10 seconds maximum clock drift

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");    // Date formatter
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmssSSS");   // Time formatter

    private long lastTimestamp = -1L;
    private long sequence = 0L;

    private final Lock lock = new ReentrantLock();
    private final NodeIdService nodeIdService;

    public SnowFlakeIdGenerator(NodeIdService nodeIdService) {
        this.nodeIdService = nodeIdService;
//        log.info(INIT_LOG, nodeIdService.getNodeId());
    }

    // Generates a unique distributed ID in format: yyyyMMdd-HHmmssSSS-nodeId-sequence
    public String generateId() {
        lock.lock();
        try {
            long currentTimestamp = currentTimeMillis();
            long nodeId = nodeIdService.getNodeId();

            // Log node ID on first usage (after Eureka is ready)
            if (lastTimestamp == -1L) {  // First call detection
                log.info(INIT_LOG, nodeId, nodeIdService.getNodeIdType());
            }

            // Handle clock moving backwards (NTP adjustment, system clock changes)
            if (currentTimestamp < lastTimestamp) {
                long driftMs = lastTimestamp - currentTimestamp;
                handleClockBackwards(driftMs);
                currentTimestamp = currentTimeMillis();

                // Re-check after handling clock drift
                if (currentTimestamp < lastTimestamp) {
                    throw new IllegalStateException(String.format(CLOCK_STILL_BACKWARDS_ERROR, lastTimestamp - currentTimestamp));
                }
            }

            // Manage sequence within the same millisecond
            if (currentTimestamp == lastTimestamp) {
                sequence = (sequence + 1) & MAX_SEQUENCE;
                if (sequence == 0) {
                    currentTimestamp = waitNextMillis(lastTimestamp);  // Sequence exhausted, wait for next ms
                }
            } else {
                sequence = 0L;  // New millisecond, reset sequence
            }

            lastTimestamp = currentTimestamp;
            return formatId(currentTimestamp, nodeId, sequence);

        } finally {
            lock.unlock();
        }
    }

    // Formats timestamp, nodeId and sequence into human-readable ID format
    private String formatId(long timestamp, long nodeId, long sequence) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        LocalDateTime dateTime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);

        String datePart = DATE_FORMATTER.format(dateTime);    // yyyyMMdd
        String timePart = TIME_FORMATTER.format(dateTime);    // HHmmssSSS

        // Format: yyyyMMdd-HHmmssSSS-nodeId-sequence (e.g., 20250827-191807995-02-0015)
        return String.format("%s-%s-%0" + nodeIdService.getNodeIdDigits() + "d-%0" + SEQUENCE_DIGITS + "d",
                datePart, timePart, nodeId, sequence);
    }

    // Handles clock moving backwards by waiting for clock to catch up
    private void handleClockBackwards(long driftMs) {
        // Reject significant clock drift (likely system clock error)
        if (driftMs > MAX_CLOCK_DRIFT_MS) {
            String errorMsg = String.format(SIGNIFICANT_CLOCK_DRIFT_ERROR, driftMs, MAX_CLOCK_DRIFT_MS);
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        log.warn(CLOCK_DRIFT_WARN, driftMs);
        try {
            Thread.sleep(driftMs + 1);  // Wait for clock to catch up plus one ms
            log.info(CLOCK_RECOVERY_LOG);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error(CLOCK_DRIFT_INTERRUPTED_ERROR, e);
            throw new RuntimeException("Clock drift handling interrupted", e);
        }
    }

    // Waits for the next millisecond when sequence is exhausted in current ms
    private long waitNextMillis(long lastTimestamp) {
        log.debug(SEQUENCE_EXHAUSTED_DEBUG, lastTimestamp);

        long timestamp = currentTimeMillis();
        long startWait = System.nanoTime();

        // Wait until we enter a new millisecond
        while (timestamp <= lastTimestamp) {
            try {
                Thread.sleep(0, 1000); // 1 microsecond sleep to avoid busy waiting
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error(WAIT_INTERRUPTED_ERROR, e);
                throw new RuntimeException("Wait interrupted", e);
            }
            timestamp = currentTimeMillis();
        }

        // Log if wait was longer than expected
        long waitDurationNs = System.nanoTime() - startWait;
        if (waitDurationNs > TimeUnit.MILLISECONDS.toNanos(1)) {
            log.debug(WAIT_DURATION_DEBUG, waitDurationNs);
        }

        return timestamp;
    }

    private long currentTimeMillis() {
        return System.currentTimeMillis();  // Wrapper for testability
    }
}