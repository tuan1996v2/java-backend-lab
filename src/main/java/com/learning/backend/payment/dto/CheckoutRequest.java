package com.learning.backend.payment.dto;

import com.learning.backend.payment.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {

    @NotNull(message = "ID đơn hàng là bắt buộc")
    private Long orderId;

    @NotNull(message = "Phương thức thanh toán là bắt buộc")
    private PaymentMethod method;

    /** Phần trăm VAT (vd: 8 hoặc 10) */
    @DecimalMin(value = "0.0", message = "VAT không được âm")
    private BigDecimal vatPercent = BigDecimal.valueOf(8);

    /** Số tiền giảm giá voucher (nếu có) */
    @DecimalMin(value = "0.0", message = "Giảm giá không được âm")
    private BigDecimal discountAmount = BigDecimal.ZERO;
}
