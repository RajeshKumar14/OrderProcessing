package com.kpmg.OrderService.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderEvent(
		String eventId, Long orderId, String customerUsername,
		String eventType, BigDecimal ammount, LocalDateTime timestamp) {

}
