package com.kpmg.OrderService.controller;

import com.kpmg.OrderService.dto.OrderDtos.*;
import com.kpmg.OrderService.entity.OrderStatus;
import com.kpmg.OrderService.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Orders", description = "Order Management APIs")
public class OrderController {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	@Autowired
	private OrderService orderService;

	@PostMapping
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "Create a new order (CUSTOMER only) and trigger payment authorization(CUSTOMER only)")
	public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request,
			Authentication authentication) {
		OrderResponse response = orderService.createOrder(request, authentication.getName());
		HttpStatus httpStatus=response.status()==OrderStatus.PAYMENT_PENDING?
				HttpStatus.ACCEPTED:HttpStatus.CREATED;
		return ResponseEntity.status(httpStatus).body(response);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@Operation(summary = "Get order by ID (Owner or ADMIN)")
	public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id, Authentication authentication) {
		return ResponseEntity.ok(orderService.getOrder(id, authentication.getName(), isAdmin(authentication)));
	}

	@GetMapping("/{page}/{size}")
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@Operation(summary = "List orders with pagination (ADMIN sees all, CUSTOMER sees own)")
	public ResponseEntity<Page<OrderResponse>> getOrders(@PathVariable Integer page, @PathVariable Integer size,
			Authentication authentication) {
		return ResponseEntity
				.ok(orderService.getListOrders(authentication.getName(), isAdmin(authentication), page, size));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "Update a PENDING_ORDER order (Owner only)")
	public ResponseEntity<OrderResponse> updateOrder(@PathVariable Long id,
			@Valid @RequestBody UpdateOrderRequest request, Authentication authentication) {
		return ResponseEntity.ok(orderService.updateOrder(id, request, authentication.getName()));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Delete an order by ID (ADMIN only)")
	public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
		orderService.deleteOrder(id);
		return ResponseEntity.noContent().build();
	}

	private boolean isAdmin(Authentication auth) {
		return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
	}
}
