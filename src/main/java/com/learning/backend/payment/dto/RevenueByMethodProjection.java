package com.learning.backend.payment.dto;

import java.math.BigDecimal;

/**
 * Interface Projection nhận kết quả Native SQL báo cáo doanh thu theo phương thức thanh toán.
 * Tên getter phải khớp với alias (`AS ...`) trong câu SELECT.
 */
public interface RevenueByMethodProjection {
    String getMethod();
    Long getTotalOrders();
    BigDecimal getTotalRevenue();
}
