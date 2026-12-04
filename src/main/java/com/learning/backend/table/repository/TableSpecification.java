package com.learning.backend.table.repository;

import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.entity.DiningTable;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TableSpecification {

    private TableSpecification() {
    }

    /**
     * BÀI TẬP BÀN ĂN (Phần 1/3 — Specification lọc động nhiều tiêu chí):
     * - Ngữ cảnh App Mobile: Nhân viên lễ tân mở màn hình "Sơ đồ bàn" và lọc theo:
     * tên/mã bàn (`keyword`), khu vực (`area`), số ghế tối thiểu (`minCapacity`),
     * hoặc trạng thái (`status`).
     * - Yêu cầu cụ thể:
     * Viết hàm `public static Specification<DiningTable> filter(TableFilterRequest
     * filter)`
     * 1. Luôn lọc `deleted = false` (`cb.isFalse(root.get("deleted"))`).
     * 2. Nếu `filter != null`:
     * - `filter.getKeyword()` khác null & không blank -> lọc `code` HOẶC `name`
     * chứa keyword (không phân biệt hoa/thường).
     * - `filter.getArea()` khác null & không blank -> lọc `area` bằng
     * `filter.getArea()`.
     * - `filter.getMinCapacity() != null` -> lọc `capacity >=
     * filter.getMinCapacity()`.
     * - `filter.getStatus() != null` -> lọc `status == filter.getStatus()`.
     * - Ví dụ SQL khi lọc `area="VIP"` và `minCapacity=6`:
     * `WHERE deleted = false AND area = 'VIP' AND capacity >= 6`
     * - Công cụ: `List<Predicate>`, `cb.isFalse`, `cb.like`, `cb.lower`, `cb.or`,
     * `cb.equal`, `cb.greaterThanOrEqualTo`, `cb.and(...)`.
     */
    // TODO 1: Viết hàm `public static Specification<DiningTable>
    // filter(TableFilterRequest filter)` tại đây
    public static Specification<DiningTable> filter(TableFilterRequest filter) {
        Boolean emptyKeyword = filter.getKeyword() == null || filter.getKeyword().isBlank();
        Boolean emptyArea = filter.getArea() == null || filter.getArea().isBlank();
        Boolean emptyMinCapacity = filter.getMinCapacity() == null;
        Boolean emptyStatus = filter.getStatus() == null;

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("deleted")));
            if (!emptyKeyword) {
                String patternKeyWork = "%" + filter.getKeyword().trim().toLowerCase() + "%";
                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), patternKeyWork),
                                cb.like(cb.lower(root.get("code")), patternKeyWork)));

            }
            if (!emptyArea) {

                String patternArea = "%" + filter.getArea().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("area")), patternArea));
            }
            if (!emptyMinCapacity) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("capacity"), filter.getMinCapacity()));
            }
            if (!emptyStatus) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));

        };
    }
}
