package com.kpmg.NotificationService.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.kpmg.NotificationService.dto.NotificationResponse;
import com.kpmg.NotificationService.dto.OrderEvent;
import com.kpmg.NotificationService.entity.Notification;
import com.kpmg.NotificationService.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveNotification(OrderEvent event) {

        if (repository.existsByEventId(event.eventId())) {
            return;
        }

        Notification notification = new Notification();

        notification.setEventId(event.eventId());
        notification.setOrderId(event.orderId());
        notification.setEventType(event.eventType());
        notification.setMessage(event.message());

        repository.save(notification);
    }

    @Transactional(readOnly = true)
    public NotificationResponse getById(Long id) {

        Notification notification = repository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found: " + id
                    )
                );

        return convert(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getByOrderId(Long orderId) {

        return repository.findByOrderId(orderId)
                .stream()
                .map(this::convert)
                .toList();
    }

    private NotificationResponse convert(Notification entity) {

        return new NotificationResponse(
                entity.getId(),
                entity.getEventId(),
                entity.getOrderId(),
                entity.getEventType(),
                entity.getMessage(),
                entity.getCreatedAt()
        );
    }
}
