package com.kpmg.OrderService.dto;

import java.math.BigDecimal;

public record PaymentClientRequest(Long orderId, BigDecimal amount) {

}
