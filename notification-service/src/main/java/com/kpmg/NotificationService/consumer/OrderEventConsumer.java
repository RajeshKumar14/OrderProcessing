package com.kpmg.NotificationService.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;

import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;

import org.springframework.stereotype.Component;

import com.kpmg.NotificationService.dto.OrderEvent;
import com.kpmg.NotificationService.service.NotificationService;

@Component
public class OrderEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventConsumer.class);

    private final NotificationService service;

    public OrderEventConsumer(NotificationService service) {
        this.service = service;
    }

    @KafkaListener(
        topics = "${kafka.topic.order-events}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(
            @Payload OrderEvent event,
            @Header(
            	    name = KafkaHeaders.RECEIVED_KEY,
            	    required = false
            	) String key) {

        log.info(
            "Received event {} for order {} with key {}",
            event.eventId(),
            event.orderId(),
            key
        );

        service.saveNotification(event);

        log.info(
            "Notification processed for order {}",
            event.orderId()
        );
    }
}