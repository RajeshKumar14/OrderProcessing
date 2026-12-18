package com.kpmg.PaymentService.controller;

import com.kpmg.PaymentService.dto.PaymentRequest;
import com.kpmg.PaymentService.dto.PaymentResponse;
import com.kpmg.PaymentService.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@Tag(name = "Payments", description = "Payment Authorization & Lookup APIs")
public class PaymentController {

	@Autowired
	private PaymentService paymentService;

	@PostMapping("/authorize")
	@Operation(summary = "Authorize a payment idempotently by orderId")
	public ResponseEntity<PaymentResponse> authorizePayment(@Valid @RequestBody PaymentRequest request)
			throws Exception {
		PaymentResponse response = paymentService.authorizePayment(request);
		return ResponseEntity.ok(response);
	}

	@GetMapping("/{paymentId}")
	@Operation(summary = "Get payment details by PaymentId")
	public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long paymentId)throws Exception {
		PaymentResponse response = paymentService.getPaymentById(paymentId);
		return ResponseEntity.ok(response);
	}

	@GetMapping
	@Operation(summary = "Get payment details by OrderId")
	public ResponseEntity<PaymentResponse> getPaymentByOrderId(@RequestParam Long paymentOrderId) {

		PaymentResponse response = paymentService.getPaymentByOrderId(paymentOrderId);
		return ResponseEntity.ok(response);
	}
}
