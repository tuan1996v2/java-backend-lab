package com.learning.backend.order.repository;

import com.learning.backend.order.dto.OrderFilterRequest;
import com.learning.backend.order.entity.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    private OrderSpecification() {
    }

    // TODO 1 (Tự lực): Viết hàm `public static Specification<Order>
    // filter(OrderFilterRequest filter)`
    // Yêu cầu:
    // - Luôn lọc `deleted = false`
    // - Nếu `filter != null`: lọc `tableId` (nếu != null) và `status` (nếu != null)

    public static Specification<Order> filter(OrderFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (filter != null && filter.getTableId() != null) {
                predicates.add(cb.equal(root.get("tableId"), filter.getTableId()));
            }
            if (filter != null && filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // public static Specification<Order> filter(OrderFilterRequest filter) {
    // Boolean emptyTableId = filter.getTableId() == null;
    // Boolean emptyStatus = filter.getStatus() == null;
    // return (root, query, cb) -> {
    // List<Predicate> predicate = new ArrayList<>();
    // predicate.add(cb.isFalse(root.get("deleted")));
    // if (!emptyTableId) {
    // String patternTableId = "%" + filter.getTableId().trim().toLowerCase() + "%";
    // predicate.add(cb.like(cb.lower(root.get("id")), patternTableId));
    // }
    // if (!emptyStatus) {
    // predicate.add(cb.like(cb.lower(root.get("status")),
    // filter.getStatus().trim().toLowerCase()));
    // }
    // return cb.and(predicate.toArray(new predicate[0]));

    // };

    // }

}
