package com.kpmg.OrderService.service;

import com.kpmg.OrderService.client.PaymentGateway;
import com.kpmg.OrderService.controller.OrderController;
import com.kpmg.OrderService.dto.OrderDtos.*;
import com.kpmg.OrderService.dto.OrderEvent;
import com.kpmg.OrderService.dto.PaymentClientResponse;
import com.kpmg.OrderService.entity.Order;
import com.kpmg.OrderService.entity.OrderStatus;
import com.kpmg.OrderService.exception.InvalidOrderStateException;
import com.kpmg.OrderService.exception.ResourceNotFoundException;
import com.kpmg.OrderService.repository.OrderRepository;

import java.time.LocalDateTime;

import org.apache.kafka.common.Uuid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private PaymentGateway paymentGateway;

	@Autowired
	private ApplicationEventPublisher applicationEventPublisher;

	@Transactional
	public OrderResponse createOrder(CreateOrderRequest request, String username) {
		Order order = new Order();
		order.setCustomerUsername(username);
		order.setProductName(request.productName());
		order.setQuantity(request.quantity());
		order.setAmount(request.amount());
		order.setStatus(OrderStatus.PAYMENT_PENDING);

		order = orderRepository.saveAndFlush(order);

		PaymentClientResponse paymentClientResponse = paymentGateway.authorizedWithResilience(order.getId(),
				order.getAmount());
		if ("APPROVED".equals(paymentClientResponse.status())) {
			order.setStatus(OrderStatus.CONFIRMED);
			order.setPaymentId(paymentClientResponse.paymentId());
			order = orderRepository.save(order);
			publishEvent(order);
			return toResponse(order,"Order confirmed");

		} else if("REJECTED".equals(paymentClientResponse.status())){
			order.setStatus(OrderStatus.PAYMENT_REJECTED);
			order.setPaymentId(paymentClientResponse.paymentId());
			order = orderRepository.save(order);
			publishEvent(order);
			return toResponse(order,"Payment rejected");
		}else {
			return toResponse(order, "Payment processing delayed; order queued for retray");
		}
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrder(Long id, String username, boolean isAdmin) {
		Order order = findOrderOrThrow(id);
		if (!isAdmin && !order.getCustomerUsername().equals(username)) {
			throw new AccessDeniedException("You are not authorized to view this order");
		}
		return toResponse(order,"Success");
	}

	@Transactional(readOnly = true)
	public Page<OrderResponse> getListOrders(String username, boolean isAdmin, Integer page, Integer size) {
		Pageable pageable = PageRequest.of(
				page,
			    size
			);
		Page<Order> listOrder = isAdmin ? orderRepository.findAll(pageable)
				: orderRepository.findByCustomerUsername(username, pageable);
		
		return listOrder.map(o->toResponse(o,null));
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
		
		// Hibernate checks version automatically
		Order updated = orderRepository.saveAndFlush(order);
		return toResponse(updated, "Order updated");
	}

	@Transactional
	public void deleteOrder(Long id) {
		Order order = findOrderOrThrow(id);
		orderRepository.delete(order);
	}

	private Order findOrderOrThrow(Long id) {
		return orderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
	}

	private OrderResponse toResponse(Order order, String msg) {
		return new OrderResponse(order.getId(), order.getCustomerUsername(), order.getProductName(),
				order.getQuantity(), order.getAmount(), order.getStatus(), order.getPaymentId(), order.getCreatedAt(),
				order.getUpdatedAt(), order.getVersion(),msg);
	}

	private void publishEvent(Order order) {
		applicationEventPublisher.publishEvent(new OrderEvent(Uuid.randomUuid().toString(), order.getId(),
				order.getCustomerUsername(), order.getStatus().name(), order.getAmount(), LocalDateTime.now()));

	}
}
