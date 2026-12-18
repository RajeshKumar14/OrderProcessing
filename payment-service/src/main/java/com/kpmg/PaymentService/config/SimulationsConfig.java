package com.kpmg.PaymentService.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "simulate")
public class SimulationsConfig {
	private long delayMs = 0L;
	private double failureRate =0.0; //Range 0.0(0%) to 1.0(100%)
}
