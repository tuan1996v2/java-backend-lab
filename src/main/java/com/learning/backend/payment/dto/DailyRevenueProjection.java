package com.learning.backend.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface DailyRevenueProjection {
    LocalDate getReportDate();
    Long getTotalOrders();
    BigDecimal getTotalRevenue();
}
