package org.example.core_service.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by  : Mahbub
 * Date        : 9/7/2025
 * Project     : Core Service
 * File        : ExceptionUtils
 */

public final class ExceptionUtils {

    private ExceptionUtils() {
        // Utility class — prevent instantiation
    }

    public static Map<String, Object> single(String key, Object value) {
        return Collections.singletonMap(key, value);
    }

    public static Map<String, Object> of(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Metadata must be key-value pairs");
        }

        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = String.valueOf(keyValues[i]);
            Object value = keyValues[i + 1];
            map.put(key, value);
        }
        return map;
    }
}

