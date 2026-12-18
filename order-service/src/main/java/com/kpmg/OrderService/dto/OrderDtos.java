package com.kpmg.OrderService.dto;

import com.kpmg.OrderService.entity.OrderStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDtos {
    public record CreateOrderRequest(
            @NotBlank(message = "Product name is required")
            @Size(max = 255, message = "Product name cannot exceed 255 characters")
            String productName,

            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity,

            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            BigDecimal amount
    ) {}

    public record UpdateOrderRequest(
            @NotBlank(message = "Product name is required")
            String productName,

            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity,

            @NotNull(message = "Amount is required")
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            BigDecimal amount,

            @NotNull(message = "Version is required for optimistic locking")
            Long version
    ) {}

    public record OrderResponse(
            Long id,
            String customerUsername,
            String productName,
            Integer quantity,
            BigDecimal amount,
            OrderStatus status,
            Long paymentId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long version,
            String message
    ) {}
}

