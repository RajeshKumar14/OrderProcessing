package com.kpmg.OrderService.repository;

import com.kpmg.OrderService.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCustomerUsername(String customerUsername, Pageable pageable);
}

