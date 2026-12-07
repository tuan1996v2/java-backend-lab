package com.learning.backend.order.repository;

import com.learning.backend.order.entity.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    // TODO 1: Khai báo `Optional<Order> findByIdAndDeletedFalse(Long id);`
    Optional<Order> findByIdAndDeletedFalse(Long id);

    /** Khóa dòng Order (SELECT ... FOR UPDATE) chống 2 thu ngân thanh toán trùng cùng lúc */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id AND o.deleted = false")
    Optional<Order> findByIdWithLock(@Param("id") Long id);

}
