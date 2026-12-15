package com.learning.backend.table.repository;

import com.learning.backend.table.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TableRepository extends JpaRepository<DiningTable, Long>, JpaSpecificationExecutor<DiningTable> {

    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);

    boolean existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(String code, Long id);

    Optional<DiningTable> findByIdAndDeletedFalse(Long id);

    Optional<DiningTable> findByCodeIgnoreCaseAndDeletedFalse(String code);

    Optional<DiningTable> findByBoundDeviceIdAndDeletedFalse(String boundDeviceId);

    long countByAreaIgnoreCaseAndDeletedFalse(String area);

    List<DiningTable> findByAreaIgnoreCaseAndDeletedFalse(String area);
}
