package com.kpmg.PaymentService.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentRequest(

        @NotNull
        Long orderId,

        @NotNull
        BigDecimal amount

) {
}
