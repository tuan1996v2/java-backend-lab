package com.learning.backend.payment.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.PaymentFilterRequest;
import com.learning.backend.payment.dto.PaymentResponse;
import com.learning.backend.payment.dto.RevenueByMethodProjection;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PaymentService {

    // TODO 1 (Payment): Khai báo `PaymentResponse checkout(CheckoutRequest
    // request);`
    PaymentResponse checkout(CheckoutRequest request);

    // TODO 2 (Specification): Khai báo `PageResponse<PaymentResponse>
    // searchPayments(PaymentFilterRequest filter, Pageable pageable);`
    PageResponse<PaymentResponse> searchPayments(PaymentFilterRequest filter, Pageable pagegable);

    // TODO 2 (Native SQL): Khai báo `List<RevenueByMethodProjection>
    // getRevenueReport();`
    List<RevenueByMethodProjection> getRevenueReport();
}
