package com.tradex.common.exception;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        Instant timestampUtc,
        int status,
        String code,
        String message,
        Map<String, String> fieldErrors
) {
}
