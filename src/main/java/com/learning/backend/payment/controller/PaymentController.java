package com.learning.backend.payment.controller;

import com.learning.backend.common.dto.ApiResponse;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.DailyRevenueProjection;
import com.learning.backend.payment.dto.PaymentFilterRequest;
import com.learning.backend.payment.dto.PaymentResponse;
import com.learning.backend.payment.dto.RevenueByMethodProjection;
import com.learning.backend.payment.dto.TopMenuItemProjection;
import com.learning.backend.payment.dto.VietQrResponse;
import com.learning.backend.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    @PreAuthorize("hasAnyRole('CASHIER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Thanh toán đơn hàng")
    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PaymentResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok("Thanh toán thành công", paymentService.checkout(request));

    }

    @PreAuthorize("hasAnyRole('CASHIER', 'MANAGER', 'ADMIN')")
    @Operation(summary = "Tìm kiếm thanh toán")
    @GetMapping("/search")
    public ApiResponse<PageResponse<PaymentResponse>> searchPayments(@ParameterObject PaymentFilterRequest filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pagegable) {
        return ApiResponse.ok(paymentService.searchPayments(filter, pagegable));
    }

    // TODO 4 (Native SQL): Viết `@GetMapping("/report")` +
    // `@PreAuthorize("hasRole('ADMIN')")`
    // trả về `ApiResponse.ok(paymentService.getRevenueReport())`
    @Operation(summary = "Báo cáo doanh thu theo phương thức thanh toán")
    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<RevenueByMethodProjection>> getRevenueReport() {
        return ApiResponse.ok(paymentService.getRevenueReport());
    }

    @Operation(summary = "Báo cáo doanh thu theo ngày")
    @GetMapping("/report/daily")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<DailyRevenueProjection>> getDailyRevenueReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ApiResponse.ok(paymentService.getDailyRevenueReport(fromDate, toDate));
    }

    @Operation(summary = "Top món ăn bán chạy nhất")
    @GetMapping("/report/top-items")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ApiResponse<List<TopMenuItemProjection>> getTopSellingItems(
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.ok(paymentService.getTopSellingItems(limit));
    }

    @Operation(summary = "Tạo mã VietQR thanh toán cho đơn hàng (Khách tại bàn / Thu ngân)")
    @GetMapping("/vietqr/{orderId}")
    public ApiResponse<VietQrResponse> generateVietQr(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "0") BigDecimal vatPercent,
            @RequestParam(defaultValue = "0") BigDecimal discountAmount) {
        return ApiResponse.ok(paymentService.generateVietQr(orderId, vatPercent, discountAmount));
    }
}
