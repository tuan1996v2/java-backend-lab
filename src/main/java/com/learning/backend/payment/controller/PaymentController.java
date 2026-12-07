package com.learning.backend.payment.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.PaymentResponse;
import com.learning.backend.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment (Thu ngân)", description = "API thanh toán hóa đơn")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * BÀI TẬP PAYMENT (Phần 2/2 — Controller Checkout):
     * - Ngữ cảnh App Thu ngân: App gọi `POST /api/payments/checkout`.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Operation(summary = "Thanh toán đơn hàng")`,
     * `@PostMapping("/checkout")`, `@ResponseStatus(HttpStatus.CREATED)`
     * 2. Nhận `@Valid @RequestBody CheckoutRequest request`
     * 3. Trả về `ApiResponse.ok("Thanh toán thành công",
     * paymentService.checkout(request))`
     */
    // TODO 3 (Payment): Viết endpoint `checkout` tại đây
    @Operation(summary = "Thanh toán đơn hàng")
    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PaymentResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok("Thanh toán thành công", paymentService.checkout(request));

    }
}
