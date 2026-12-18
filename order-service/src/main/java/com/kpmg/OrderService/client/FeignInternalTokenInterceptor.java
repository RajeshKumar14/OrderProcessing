package com.kpmg.OrderService.client;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import feign.RequestInterceptor;
import feign.RequestTemplate;

@Component
public class FeignInternalTokenInterceptor implements RequestInterceptor{

	private static final Logger log = LoggerFactory.getLogger(PaymentGateway.class);

	@Value("${security.internal.token}")
	private String internalToken;
	
	@Override
	public void apply(RequestTemplate template) {
		template.header("x-internal-token", internalToken);
		log.info("Request headers:{}",template.headers().toString());
	}
}
