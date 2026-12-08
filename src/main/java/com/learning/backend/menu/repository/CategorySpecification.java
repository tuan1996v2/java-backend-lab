package com.learning.backend.menu.repository;

import com.learning.backend.menu.dto.CategoryFilterRequest;
import com.learning.backend.menu.entity.Category;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class CategorySpecification {

    private CategorySpecification() {
    }

    // TODO 1: Viết `public static Specification<Category>
    // filter(CategoryFilterRequest filter)`
    // Yêu cầu:
    // - Luôn lọc `deleted = false`
    // - Nếu `filter != null`:
    // + `keyword` khác null & không blank -> lọc `name` chứa `keyword` (không phân
    // biệt hoa/thường)
    // + `active != null` -> lọc `active == filter.getActive()`
    public static Specification<Category> filter(CategoryFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.isFalse(root.get("deleted")));
            if (filter != null && filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String keyWork = filter.getKeyword().trim().toLowerCase();
                String partterName = "%" + keyWork + "%";
                predicate.add(cb.like(cb.lower(root.get("name")), partterName));
            }
            if (filter != null && filter.getActive() != null) {
                predicate.add(cb.equal(root.get("active"), filter.getActive()));
            }
            return cb.and(predicate.toArray(new Predicate[0]));

        };

    }
}
