package com.learning.backend.payment.repository;

import com.learning.backend.payment.dto.DailyRevenueProjection;
import com.learning.backend.payment.dto.RevenueByMethodProjection;
import com.learning.backend.payment.dto.TopMenuItemProjection;
import com.learning.backend.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment> {

    // TODO 1 (Native SQL): Viết `@Query(value = "...", nativeQuery = true)` trả về
    // `List<RevenueByMethodProjection> getRevenueByMethod();`
    // Gợi ý SQL: SELECT method AS method, COUNT(*) AS totalOrders,
    // COALESCE(SUM(final_amount), 0) AS totalRevenue FROM payments WHERE deleted =
    // false GROUP BY method
    @Query(value = """
            SELECT method AS method,
            COUNT(*) AS totalOrders,
            COALESCE(SUM(final_amount),0) AS totalRevenue
            FROM payments
            WHERE deleted = false
            GROUP BY method
                """, nativeQuery = true)
    List<RevenueByMethodProjection> getRevenueByMethod();

    @Query(value = """
            SELECT CAST(created_at AS DATE) AS reportDate,
            COUNT(*) AS totalOrders,
            COALESCE(SUM(final_amount), 0) AS totalRevenue
            FROM payments
            WHERE deleted = false
              AND created_at >= :fromDate
              AND created_at <= :toDate
            GROUP BY CAST(created_at AS DATE)
            ORDER BY reportDate ASC
            """, nativeQuery = true)
    List<DailyRevenueProjection> getDailyRevenue(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate);

    @Query(value = """
            SELECT oi.menu_item_id AS menuItemId,
            oi.item_name AS itemName,
            COALESCE(SUM(oi.quantity), 0) AS totalQuantity,
            COALESCE(SUM(oi.line_total), 0) AS totalRevenue
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            WHERE oi.deleted = false
              AND o.deleted = false
              AND o.status = 'PAID'
            GROUP BY oi.menu_item_id, oi.item_name
            ORDER BY totalQuantity DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<TopMenuItemProjection> getTopSellingItems(@Param("limit") int limit);
}
