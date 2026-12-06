package com.kpmg.OrderService.service;

import com.kpmg.OrderService.dto.OrderDtos.*;
import com.kpmg.OrderService.entity.Order;
import com.kpmg.OrderService.entity.OrderStatus;
import com.kpmg.OrderService.exception.InvalidOrderStateException;
import com.kpmg.OrderService.exception.ResourceNotFoundException;
import com.kpmg.OrderService.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String username) {
        Order order = Order.builder()
                .customerUsername(username)
                .productName(request.productName())
                .quantity(request.quantity())
                .amount(request.amount())
                .status(OrderStatus.PAYMENT_PENDING)
                .build();

        Order saved = orderRepository.save(order);
        log.info("Created order id={} for user={}", saved.getId(), username);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id, String username, boolean isAdmin) {
        Order order = findOrderOrThrow(id);
        if (!isAdmin && !order.getCustomerUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to view this order");
        }
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(String username, boolean isAdmin, Pageable pageable) {
        Page<Order> page = isAdmin
                ? orderRepository.findAll(pageable)
                : orderRepository.findByCustomerUsername(username, pageable);
        return page.map(this::toResponse);
    }

    @Transactional
    public OrderResponse updateOrder(Long id, UpdateOrderRequest request, String username) {
        Order order = findOrderOrThrow(id);

        if (!order.getCustomerUsername().equals(username)) {
            throw new AccessDeniedException("Only the order owner can update this order");
        }
        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new InvalidOrderStateException("Order can only be updated while in PAYMENT_PENDING state");
        }
        if (!order.getVersion().equals(request.version())) {
            throw new OptimisticLockingFailureException("Order was modified by another transaction. Expected version: "
                    + order.getVersion() + ", provided: " + request.version());
        }

        order.setProductName(request.productName());
        order.setQuantity(request.quantity());
        order.setAmount(request.amount());

        Order updated = orderRepository.saveAndFlush(order);
        log.info("Updated order id={} to version={}", updated.getId(), updated.getVersion());
        return toResponse(updated);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = findOrderOrThrow(id);
        orderRepository.delete(order);
        log.info("Deleted order id={}", id);
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerUsername(),
                order.getProductName(),
                order.getQuantity(),
                order.getAmount(),
                order.getStatus(),
                order.getPaymentId(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getVersion()
        );
    }
}

