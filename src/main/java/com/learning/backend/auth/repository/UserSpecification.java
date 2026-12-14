package com.learning.backend.auth.repository;

import com.learning.backend.auth.dto.UserFilterRequest;
import com.learning.backend.auth.entity.User;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    private UserSpecification() {
    }

    // TODO 1 (Tự lực): Viết `public static Specification<User>
    // filter(UserFilterRequest filter)`
    // Yêu cầu:
    // - Luôn lọc `deleted = false`
    // - Nếu `filter != null`:
    // + `keyword` khác null & không blank -> lọc `username` HOẶC `fullName` chứa
    // `keyword` (không phân biệt hoa/thường)
    // + `role != null` -> lọc `role == filter.getRole()`
    // + `active != null` -> lọc `active == filter.getActive()`

    public static Specification<User> filter(UserFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.isFalse(root.get("deleted")));
            if (filter != null && filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String keyWork = filter.getKeyword().trim().toLowerCase();
                String patter = "%" + keyWork + "%";
                predicate.add(cb.or(cb.like(cb.lower(root.get("username")), patter),
                        cb.like(cb.lower(root.get("fullName")), patter)));

            }
            if (filter != null && filter.getRole() != null) {
                predicate.add(cb.equal(root.get("role"), filter.getRole()));
            }
            if (filter != null && filter.getActive() != null) {
                predicate.add(cb.equal(root.get("active"), filter.getActive()));
            }
            return cb.and(predicate.toArray(new Predicate[0]));

        };
    }
}
