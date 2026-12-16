package com.learning.backend.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VietQrResponse {
    private Long orderId;
    private String orderCode;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String bankId;
    private String accountNo;
    private String accountName;
    private String addInfo;
    private String qrCodeUrl;
}
