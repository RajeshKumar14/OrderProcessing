package com.kpmg.NotificationService.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String eventId,
        Long orderId,
        String eventType,
        String message,
        LocalDateTime createdAt
) {
}
