package com.learning.backend.table.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.TableStatus;
import org.springframework.data.domain.Pageable;

public interface TableService {

    PageResponse<TableResponse> searchTables(TableFilterRequest filter, Pageable pageable);

    TableResponse getTableById(Long id);

    TableResponse createTable(CreateTableRequest request);

    TableResponse updateTable(Long id, CreateTableRequest request);

    void deleteTable(Long id);

    TableResponse updateTableStatus(Long id, TableStatus status);

    TableResponse transferTable(Long fromTableId, Long toTableId);
}
