package com.learning.backend.order.repository;

import com.learning.backend.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // TODO 1: Khai báo `Optional<Order> findByIdAndDeletedFalse(Long id);`
    Optional<Order> findByIdAndDeletedFalse(Long id);

}
