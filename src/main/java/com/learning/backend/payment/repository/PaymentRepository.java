package com.learning.backend.payment.repository;

import com.learning.backend.payment.dto.RevenueByMethodProjection;
import com.learning.backend.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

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
            COALESCE(SUM(final_amount),0) AS totalRevenue,
            FROM payments
            WHERE deleted = false
            GROUP BY method
                """, nativeQuery = true)
    List<RevenueByMethodProjection> getRevenueByMethod();
}
