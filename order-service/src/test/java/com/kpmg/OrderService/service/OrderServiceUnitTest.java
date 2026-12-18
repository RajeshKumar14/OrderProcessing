package com.kpmg.OrderService.service;

import com.kpmg.OrderService.dto.OrderDtos.*;
import com.kpmg.OrderService.entity.Order;
import com.kpmg.OrderService.entity.OrderStatus;
import com.kpmg.OrderService.exception.InvalidOrderStateException;
import com.kpmg.OrderService.exception.ResourceNotFoundException;
import com.kpmg.OrderService.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_shouldSaveAndReturnPendingOrder() {
        CreateOrderRequest req = new CreateOrderRequest("Laptop", 1, new BigDecimal("4500.00"));
        Order saved = new Order();
        saved.setId(1L);
        saved.setCustomerUsername("alice");
        saved.setProductName("Laptop");
        saved.setQuantity(1);
        saved.setAmount(new BigDecimal("4500.00"));
        saved.setStatus(OrderStatus.PAYMENT_PENDING);
        saved.setVersion(0L);
        
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        OrderResponse res = orderService.createOrder(req, "alice");
        assertEquals(1L, res.id());
        assertEquals(OrderStatus.PAYMENT_PENDING, res.status());
    }

    @Test
    void getOrderById_whenNotOwnerAndNotAdmin_shouldThrowAccessDenied() {
    	Order order = new Order();
    	order.setId(1L);
    	order.setCustomerUsername("alice");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () -> orderService.getOrder(1L, "bob", false));
    }

    @Test
    void updateOrder_whenConfirmed_shouldThrowInvalidState() {
    	Order order = new Order();
    	order.setId(1L);
    	order.setCustomerUsername("alice");
    	order.setStatus(OrderStatus.CONFIRMED);
    	order.setVersion(0L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        UpdateOrderRequest req = new UpdateOrderRequest("Mouse", 1, new BigDecimal("500.00"), 0L);
        assertThrows(InvalidOrderStateException.class, () -> orderService.updateOrder(1L, req, "alice"));
    }

    @Test
    void updateOrder_whenVersionMismatch_shouldThrowOptimisticLock() {
    	Order order = new Order();
    	order.setId(1L);
    	order.setCustomerUsername("alice");
    	order.setStatus(OrderStatus.PAYMENT_PENDING);
    	order.setVersion(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        UpdateOrderRequest req = new UpdateOrderRequest("Mouse", 1, new BigDecimal("500.00"), 0L);
        assertThrows(OptimisticLockingFailureException.class, () -> orderService.updateOrder(1L, req, "alice"));
    }

    @Test
    void deleteOrder_whenNotFound_shouldThrowNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.deleteOrder(99L));
    }
}

