package com.learning.backend.table.repository;

import com.learning.backend.table.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TableRepository extends JpaRepository<DiningTable, Long>, JpaSpecificationExecutor<DiningTable> {

    // TODO 1 (Luyện tập Table): Khai báo `boolean
    // existsByCodeIgnoreCaseAndDeletedFalse(String code);`
    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);
}
