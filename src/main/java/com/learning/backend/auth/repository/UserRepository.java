package com.learning.backend.auth.repository;

import com.learning.backend.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByIdAndDeletedFalse(Long id);

    Optional<User> findByUsernameAndDeletedFalse(String username);

    boolean existsByUsernameIgnoreCaseAndDeletedFalse(String username);

    boolean existsByStaffCode(String staffCode);

    Optional<User> findByStaffCodeAndDeletedFalse(String staffCode);
}
