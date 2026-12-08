package com.example.demo.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponseDto(
    Instant timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors
) {
    public static ErrorResponseDto of(int status, String error, String message, String path) {
        return new ErrorResponseDto(Instant.now(), status, error, message, path, Map.of());
    }

    public static ErrorResponseDto of(int status, String error, String message, String path,
                                       Map<String, String> validationErrors) {
        return new ErrorResponseDto(Instant.now(), status, error, message, path, validationErrors);
    }
}