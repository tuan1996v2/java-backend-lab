package com.learning.backend.order.repository;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import com.learning.backend.order.entity.OrderItem;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderIdAndDeletedFalse(Long id);

    List<OrderItem> findByOrderIdInAndDeletedFalseAndKitchenStatusInOrderByCreatedAtAscIdAsc(
            Collection<Long> orderIds,
            Collection<KitchenItemStatus> statuses);

    List<OrderItem> findAllByIdInAndDeletedFalse(Collection<Long> ids);
}
