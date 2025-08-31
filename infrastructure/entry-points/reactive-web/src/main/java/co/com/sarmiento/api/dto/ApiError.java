package co.com.sarmiento.api.dto;

import java.time.LocalDateTime;

public record ApiError(
        String path,
        String message,
        int status,
        String error,
        LocalDateTime timestamp
) {}