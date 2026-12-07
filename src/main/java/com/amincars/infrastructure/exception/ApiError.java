package com.amincars.infrastructure.exception;

import java.time.Instant;
import java.util.List;

public record ApiError(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        String path,
        List<FieldErrorDetail> details
) {
    public record FieldErrorDetail(String field, String message) {
    }
}
