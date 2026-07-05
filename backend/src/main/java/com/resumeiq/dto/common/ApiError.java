package com.resumeiq.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        int status,
        String message,
        List<String> errors,
        Map<String, String> fieldErrors,
        LocalDateTime timestamp
) {

    public static ApiError of(int status, String message) {
        return new ApiError(status, message, null, null, LocalDateTime.now());
    }

    public static ApiError of(int status, String message, List<String> errors) {
        return new ApiError(status, message, errors, null, LocalDateTime.now());
    }

    public static ApiError withFieldErrors(int status, String message, Map<String, String> fieldErrors) {
        return new ApiError(status, message, null, fieldErrors, LocalDateTime.now());
    }
}
