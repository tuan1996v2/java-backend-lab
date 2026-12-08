package com.learning.backend.payment.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.PaymentFilterRequest;
import com.learning.backend.payment.dto.PaymentResponse;
import org.springframework.data.domain.Pageable;

public interface PaymentService {

    // TODO 1 (Payment): Khai báo `PaymentResponse checkout(CheckoutRequest
    // request);`
    PaymentResponse checkout(CheckoutRequest request);

    // TODO 2 (Specification): Khai báo `PageResponse<PaymentResponse>
    // searchPayments(PaymentFilterRequest filter, Pageable pageable);`
    PageResponse<PaymentResponse> searchPayments(PaymentFilterRequest filter, Pageable pagegable);
}
