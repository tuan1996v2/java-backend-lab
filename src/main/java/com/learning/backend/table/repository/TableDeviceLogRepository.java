package com.learning.backend.table.repository;

import com.learning.backend.table.entity.TableDeviceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TableDeviceLogRepository extends JpaRepository<TableDeviceLog, Long> {

    List<TableDeviceLog> findByTableIdAndDeletedFalseOrderByIdDesc(Long tableId);

    List<TableDeviceLog> findTop50ByDeletedFalseOrderByIdDesc();
}
