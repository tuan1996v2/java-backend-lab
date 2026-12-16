package com.learning.backend.payment.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.common.realtime.RealtimeEventService;
import com.learning.backend.order.dto.OrderResponse;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderRepository;
import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.DailyRevenueProjection;
import com.learning.backend.payment.dto.PaymentFilterRequest;
import com.learning.backend.payment.dto.PaymentResponse;
import com.learning.backend.payment.dto.RevenueByMethodProjection;
import com.learning.backend.payment.dto.TopMenuItemProjection;
import com.learning.backend.payment.dto.VietQrResponse;
import com.learning.backend.payment.entity.Payment;
import com.learning.backend.payment.repository.PaymentRepository;
import com.learning.backend.payment.repository.PaymentSpecification;
import com.learning.backend.payment.service.PaymentService;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final TableRepository tableRepository;
    private final RealtimeEventService realtimeEventService;

    /**
     * BÀI TẬP PAYMENT (Phần 1/2 — Checkout VAT + Voucher + Lock chống thanh toán
     * trùng):
     * - Ngữ cảnh App Thu ngân: Thu ngân bấm "Thanh toán" (`POST
     * /api/payments/checkout`).
     * - Yêu cầu cụ thể (nhớ gắn `@Override` và `@Transactional`):
     * 1. Khóa & lấy `Order` bằng
     * `orderRepository.findByIdWithLock(request.getOrderId())` -> không thấy ném
     * `ResourceNotFoundException`.
     * 2. Nếu `order.getStatus() == OrderStatus.PAID` -> ném `BusinessException("Đơn
     * hàng đã được thanh toán", HttpStatus.CONFLICT)`.
     * Nếu `order.getStatus() == OrderStatus.CANCELLED` -> ném
     * `BusinessException("Đơn hàng đã bị hủy")`.
     * 3. Tính tiền bằng `BigDecimal`:
     * - `subtotal = order.getTotalAmount()`
     * - `vatAmount =
     * subtotal.multiply(request.getVatPercent()).divide(BigDecimal.valueOf(100), 2,
     * RoundingMode.HALF_UP)`
     * - `discount = request.getDiscountAmount() != null ?
     * request.getDiscountAmount() : BigDecimal.ZERO`
     * - `finalAmount =
     * subtotal.add(vatAmount).subtract(discount).max(BigDecimal.ZERO)`
     * 4. Tạo `Payment` rồi `paymentRepository.save(...)`.
     * 5. Đổi `order.setStatus(OrderStatus.PAID)` + `orderRepository.save(order)`.
     * 6. Giải phóng bàn: tìm `DiningTable` theo `order.getTableId()`, nếu có thì
     * `table.setStatus(TableStatus.AVAILABLE)` + `tableRepository.save(table)`.
     * 7. Trả về `toResponse(savedPayment)`.
     * - Công cụ: `@Transactional`, `findByIdWithLock`, `RoundingMode.HALF_UP`,
     * `BigDecimal.max(BigDecimal.ZERO)`.
     */
    // TODO 2 (Payment): Implement `checkout(CheckoutRequest request)` tại đây

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .orderId(p.getOrderId())
                .subtotal(p.getSubtotal())
                .vatAmount(p.getVatAmount())
                .discountAmount(p.getDiscountAmount())
                .finalAmount(p.getFinalAmount())
                .method(p.getMethod())
                .methodLabel(p.getMethod() != null ? p.getMethod().getLabel() : null)
                .createdAt(p.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public PaymentResponse checkout(CheckoutRequest request) {
        Order order = orderRepository.findByIdWithLock(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order"));
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BusinessException("Đơn hàng đã được thanh toán ", HttpStatus.CONFLICT);
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("Đơn hàng đã bị huỷ", HttpStatus.CONFLICT);
        }
        BigDecimal subTotal = order.getTotalAmount();
        BigDecimal vatAmount = subTotal.multiply(request.getVatPercent()).divide(BigDecimal.valueOf(100), 2,
                RoundingMode.HALF_UP);
        BigDecimal disount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal finalTotal = subTotal.add(vatAmount).subtract(disount).max(BigDecimal.ZERO);
        Payment p = Payment.builder()
                .orderId(order.getId())
                .subtotal(subTotal)
                .vatAmount(vatAmount)
                .discountAmount(disount)
                .finalAmount(finalTotal)
                .method(request.getMethod())
                .build();
        order.setStatus(OrderStatus.PAID);
        order.setPaymentRequested(false);
        orderRepository.save(order);
        Payment savedPayment = paymentRepository.save(p);
        DiningTable table = tableRepository.findById(order.getTableId()).orElse(null);
        if (table != null) {
            table.setStatus(TableStatus.AVAILABLE);
            tableRepository.save(table);
        }
        PaymentResponse response = toResponse(savedPayment);
        realtimeEventService.publish(RealtimeEventService.CHANNEL_ALL, "PAYMENT_COMPLETED", response);
        return response;
    }

    @Override
    public PageResponse<PaymentResponse> searchPayments(PaymentFilterRequest filter, Pageable pagegable) {
        Specification<Payment> spec = PaymentSpecification.filter(filter);
        Page<PaymentResponse> page = paymentRepository.findAll(spec, pagegable).map(this::toResponse);
        return PageResponse.from(page);
    }

    // TODO 3 (Native SQL): Implement `getRevenueReport()` gọi
    // `paymentRepository.getRevenueByMethod()`
    @Override
    public List<RevenueByMethodProjection> getRevenueReport() {
        return paymentRepository.getRevenueByMethod();
    }

    @Override
    public List<DailyRevenueProjection> getDailyRevenueReport(LocalDate fromDate, LocalDate toDate) {
        LocalDate end = toDate != null ? toDate : LocalDate.now();
        LocalDate start = fromDate != null ? fromDate : end.minusDays(6);
        return paymentRepository.getDailyRevenue(start.atStartOfDay(), end.atTime(LocalTime.MAX));
    }

    @Override
    public List<TopMenuItemProjection> getTopSellingItems(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return paymentRepository.getTopSellingItems(safeLimit);
    }

    @Override
    public VietQrResponse generateVietQr(Long orderId, BigDecimal vatPercent, BigDecimal discountAmount) {
        Order order = orderRepository.findByIdAndDeletedFalse(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order với id: " + orderId));
        BigDecimal safeVat = vatPercent != null ? vatPercent : BigDecimal.ZERO;
        BigDecimal safeDiscount = discountAmount != null ? discountAmount : BigDecimal.ZERO;

        BigDecimal subtotal = order.getTotalAmount();
        BigDecimal vatAmount = subtotal.multiply(safeVat).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal finalAmount = subtotal.add(vatAmount).subtract(safeDiscount).max(BigDecimal.ZERO);

        String bankId = "MB";
        String accountNo = "0901234567";
        String accountName = "NHA HANG VIET";
        String addInfo = "TT " + order.getOrderCode();

        String qrUrl = String.format(
                "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%s&addInfo=%s&accountName=%s",
                bankId,
                accountNo,
                finalAmount.setScale(0, RoundingMode.HALF_UP).toPlainString(),
                URLEncoder.encode(addInfo, StandardCharsets.UTF_8),
                URLEncoder.encode(accountName, StandardCharsets.UTF_8));

        return VietQrResponse.builder()
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .subtotal(subtotal)
                .vatAmount(vatAmount)
                .discountAmount(safeDiscount)
                .finalAmount(finalAmount)
                .bankId(bankId)
                .accountNo(accountNo)
                .accountName(accountName)
                .addInfo(addInfo)
                .qrCodeUrl(qrUrl)
                .build();
    }
}
