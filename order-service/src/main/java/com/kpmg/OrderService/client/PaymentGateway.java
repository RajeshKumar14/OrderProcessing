package com.kpmg.OrderService.client;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.kpmg.OrderService.dto.PaymentClientRequest;
import com.kpmg.OrderService.dto.PaymentClientResponse;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Component
public class PaymentGateway {

	private static final Logger log = LoggerFactory.getLogger(PaymentGateway.class);

	@Autowired
	private PaymentFeignClient feignClient;

	@CircuitBreaker(name = "PaymentService", fallbackMethod = "paymentFallback")
	@Retry(name = "PaymentService")
	public PaymentClientResponse authorizedWithResilience(Long orderId, BigDecimal amount) {
		log.info("Initiating payment authorization for orderId={}, amount={}", orderId, amount);

		PaymentClientResponse response = feignClient.paymentAuthorize(new PaymentClientRequest(orderId, amount));

		log.info("Payment authorization response received for orderId={}, status={}", orderId, response.status());

		return response;
	}

	public PaymentClientResponse paymentFallback(Long orderId, BigDecimal amount, Throwable t) {
		log.error("Payment service fallback triggered for orderId={}, amount={}, error={}", orderId, amount,
				t.getMessage());

		if (t instanceof FeignException fe && fe.status() >= 400 && fe.status() < 500) {

			log.error("Client error from Payment Service. status={}, message={}", fe.status(), fe.getMessage());

			throw fe;
		}

		log.warn("Returning PENDING status for orderId={} due to Payment Service unavailability", orderId);

		return new PaymentClientResponse(null, "PENDING");
	}

}
