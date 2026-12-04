package com.learning.backend.order.repository;

import com.learning.backend.order.entity.OrderItem;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // TODO 2: Khai báo `List<OrderItem> findByOrderIdAndDeletedFalse(Long
    // orderId);`
    List<OrderItem> findByOrderIdAndDeletedFalse(Long id);
}
