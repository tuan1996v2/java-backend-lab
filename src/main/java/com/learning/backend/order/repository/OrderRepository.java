package com.learning.backend.order.repository;

import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByIdAndDeletedFalse(Long id);

    Optional<Order> findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(Long tableId, OrderStatus status);

    List<Order> findByStatusAndDeletedFalse(OrderStatus status);

    List<Order> findByStatusAndDeletedFalseAndTableIdIn(OrderStatus status, Collection<Long> tableIds);

    /** Khóa dòng Order (SELECT ... FOR UPDATE) chống 2 thu ngân thanh toán trùng cùng lúc */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id AND o.deleted = false")
    Optional<Order> findByIdWithLock(@Param("id") Long id);

}
