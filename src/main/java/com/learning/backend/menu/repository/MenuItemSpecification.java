package com.learning.backend.menu.repository;

import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Thực hành từng bước `(root, query, cb) -> ...` với Specification.
 */
public class MenuItemSpecification {

    private MenuItemSpecification() {
    }

    // BÀI 1: Viết hàm `isNotDeleted()` trả về `Specification<MenuItem>`
    // Yêu cầu: Lọc các món chưa bị xóa mềm (field `deleted` là false).
    // Công cụ: `cb.isFalse(...)`, `root.get(...)`
    // TODO 1:
    public static Specification<MenuItem> isNotDelete() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    // BÀI 2: Viết hàm `hasCategory(Long categoryId)` trả về
    // `Specification<MenuItem>`
    // Yêu cầu: Lọc các món có `id` của `category` bằng `categoryId`.
    // Công cụ: `cb.equal(...)`, `root.get(...).get(...)`
    // TODO 2:
    public static Specification<MenuItem> hasCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    // BÀI 3: Viết hàm `hasMinPrice(BigDecimal minPrice)` trả về
    // `Specification<MenuItem>`
    // Yêu cầu: Lọc các món có giá (`price`) lớn hơn hoặc bằng `minPrice`.
    // Công cụ: `cb.greaterThanOrEqualTo(...)`, `root.get(...)`
    // TODO 3:
    public static Specification<MenuItem> hasMinPrice(BigDecimal minPrice) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<MenuItem> filter(String keyword, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, MenuItemStatus status) {
        Boolean emptyKeywork = keyword == null || keyword.isBlank();
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (!emptyKeywork) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("code")), pattern),
                                cb.like(cb.lower(root.get("name")), pattern)));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));

        };
    }
}
