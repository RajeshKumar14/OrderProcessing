package com.kpmg.OrderService.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.kpmg.OrderService.dto.OrderEvent;

@Component
public class OrderEventPublisher {

	@Autowired
	private KafkaTemplate<String, OrderEvent> kafkaTemplate;
	
	@Value("${kafka.topic.order-events}") 
	private String topic;
	
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onOrderEvent(OrderEvent event) {
		kafkaTemplate.send(topic, String.valueOf(event.orderId()),event);
	}
	
}
