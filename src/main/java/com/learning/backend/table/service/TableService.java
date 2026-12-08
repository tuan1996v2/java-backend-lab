package com.learning.backend.table.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import org.springframework.data.domain.Pageable;

public interface TableService {

    // TODO 2: Khai báo `PageResponse<TableResponse> searchTables(TableFilterRequest
    // filter, Pageable pageable);`
    PageResponse<TableResponse> searchTables(TableFilterRequest filter, Pageable pageable);

    // TODO 2 (Luyện tập Table): Khai báo `TableResponse
    // createTable(CreateTableRequest request);`
    TableResponse createTable(CreateTableRequest request);
}
