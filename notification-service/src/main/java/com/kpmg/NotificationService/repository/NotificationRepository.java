package com.kpmg.NotificationService.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kpmg.NotificationService.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    boolean existsByEventId(String eventId);

    List<Notification> findByOrderId(Long orderId);
}
