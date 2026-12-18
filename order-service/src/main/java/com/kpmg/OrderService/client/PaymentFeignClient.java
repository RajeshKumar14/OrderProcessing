package com.kpmg.OrderService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.kpmg.OrderService.dto.PaymentClientRequest;
import com.kpmg.OrderService.dto.PaymentClientResponse;


@FeignClient(name = "payment-service", url="${payment.service.url}", configuration = FeignInternalTokenInterceptor.class)
public interface PaymentFeignClient {
	
    @PostMapping("/payments/authorize")
	PaymentClientResponse paymentAuthorize(@RequestBody PaymentClientRequest paymentClientRequest);
    
}

