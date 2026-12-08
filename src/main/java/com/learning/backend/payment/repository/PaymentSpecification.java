package com.learning.backend.payment.repository;

import com.learning.backend.payment.dto.PaymentFilterRequest;
import com.learning.backend.payment.entity.Payment;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class PaymentSpecification {

    private PaymentSpecification() {
    }

    // TODO 1 (Specification): Viết `public static Specification<Payment>
    // filter(PaymentFilterRequest filter)`
    // Yêu cầu:
    // - Luôn lọc `deleted = false`
    // - Nếu `filter != null`:
    // + `orderId != null` -> `orderId == filter.getOrderId()`
    // + `method != null` -> `method == filter.getMethod()`
    // + `minAmount != null` -> `finalAmount >= filter.getMinAmount()`
    // + `maxAmount != null` -> `finalAmount <= filter.getMaxAmount()`
    public static Specification<Payment> filter(PaymentFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.isFalse(root.get("deleted")));
            if (filter != null && filter.getOrderId() != null) {
                predicate.add(cb.equal(root.get("orderId"), filter.getOrderId()));
            }
            if (filter != null && filter.getMethod() != null) {
                predicate.add(cb.equal(root.get("method"), filter.getMethod()));
            }
            if (filter != null && filter.getMinAmount() != null) {
                predicate.add(cb.greaterThanOrEqualTo(root.get("finalAmount"), filter.getMinAmount()));
            }
            if (filter != null && filter.getMaxAmount() != null) {
                predicate.add(cb.lessThanOrEqualTo(root.get("finalAmount"), filter.getMaxAmount()));
            }
            return cb.and(predicate.toArray(new Predicate[0]));
        };
    }
}
