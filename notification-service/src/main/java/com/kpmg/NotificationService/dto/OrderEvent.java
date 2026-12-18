package com.kpmg.NotificationService.dto;

public record OrderEvent(
        String eventId,
        Long orderId,
        String eventType,
        String message
) {
}
