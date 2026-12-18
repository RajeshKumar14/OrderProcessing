package com.kpmg.PaymentService.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.kpmg.PaymentService.entity.PaymentStatus;

public record PaymentResponse(

        Long paymentId,
        Long orderId,
        BigDecimal ammount,
        PaymentStatus status,
        LocalDateTime createdAt

) {
}