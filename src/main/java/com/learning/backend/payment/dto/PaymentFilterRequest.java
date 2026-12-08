package com.learning.backend.payment.dto;

import com.learning.backend.payment.entity.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFilterRequest {
    private Long orderId;
    private PaymentMethod method;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
}
