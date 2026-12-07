package com.learning.backend.payment.service;

import com.learning.backend.payment.dto.CheckoutRequest;
import com.learning.backend.payment.dto.PaymentResponse;

public interface PaymentService {

    // TODO 1 (Payment): Khai báo `PaymentResponse checkout(CheckoutRequest request);`
    PaymentResponse checkout(CheckoutRequest request);
}
