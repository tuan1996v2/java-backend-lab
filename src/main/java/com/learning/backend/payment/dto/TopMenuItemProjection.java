package com.learning.backend.payment.dto;

import java.math.BigDecimal;

public interface TopMenuItemProjection {
    Long getMenuItemId();
    String getItemName();
    Long getTotalQuantity();
    BigDecimal getTotalRevenue();
}
